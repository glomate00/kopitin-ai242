package ua.opnu.labwork2.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.opnu.labwork2.dto.request.DeliveryOrderCreateRequest;
import ua.opnu.labwork2.dto.request.DeliveryOrderUpdateRequest;
import ua.opnu.labwork2.dto.response.DeliveryOrderResponse;
import ua.opnu.labwork2.entity.Courier;
import ua.opnu.labwork2.entity.Customer;
import ua.opnu.labwork2.entity.DeliveryOrder;
import ua.opnu.labwork2.enums.DeliveryStatus;
import ua.opnu.labwork2.exception.BadRequestException;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.mapper.EntityMapper;
import ua.opnu.labwork2.repository.CourierRepository;
import ua.opnu.labwork2.repository.CustomerRepository;
import ua.opnu.labwork2.repository.DeliveryOrderRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class DeliveryOrderService {

    private final DeliveryOrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final CourierRepository courierRepository;
    private final EntityMapper mapper;

    public DeliveryOrderService(DeliveryOrderRepository orderRepository,
                                CustomerRepository customerRepository,
                                CourierRepository courierRepository,
                                EntityMapper mapper) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.courierRepository = courierRepository;
        this.mapper = mapper;
    }

    public DeliveryOrderResponse create(DeliveryOrderCreateRequest request, Long customerId) {
        // БП-2: клієнт повинен існувати
        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(() -> new ResourceNotFoundException("Клієнт", customerId));

        // БП-5: дата замовлення не повинна бути у далекому майбутньому (>30 днів)
        if (request.getOrderDate().isAfter(LocalDateTime.now().plusDays(30))) {
            throw new BadRequestException(
                "Дата замовлення не може бути більш ніж на 30 днів у майбутньому");
        }

        // БП-5: скасоване замовлення не можна створити одразу
        if (request.getStatus() == DeliveryStatus.CANCELLED) {
            throw new BadRequestException(
                "Неможливо створити замовлення зі статусом CANCELLED");
        }

        DeliveryOrder order = new DeliveryOrder(
            request.getOrderDate(),
            request.getStatus(),
            request.getDeliveryAddress().strip(),
            customer
        );
        return mapper.toDeliveryOrderResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<DeliveryOrderResponse> findAll() {
        return orderRepository.findAll().stream()
            .map(mapper::toDeliveryOrderResponse).toList();
    }

    @Transactional(readOnly = true)
    public DeliveryOrderResponse findById(Long id) {
        return mapper.toDeliveryOrderResponse(getOrderOrThrow(id));
    }

    public DeliveryOrderResponse update(Long id, DeliveryOrderUpdateRequest request, Long customerId) {
        DeliveryOrder existing = getOrderOrThrow(id);

        // БП-5: не можна повернути статус назад (DELIVERED -> PENDING)
        validateStatusTransition(existing.getStatus(), request.getStatus());

        // БП-2: клієнт повинен існувати якщо передано
        if (customerId != null) {
            Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Клієнт", customerId));
            existing.setCustomer(customer);
        }

        existing.setOrderDate(request.getOrderDate());
        existing.setStatus(request.getStatus());
        existing.setDeliveryAddress(request.getDeliveryAddress().strip());
        return mapper.toDeliveryOrderResponse(orderRepository.save(existing));
    }

    public void delete(Long id) {
        DeliveryOrder order = getOrderOrThrow(id);
        // БП-4: не можна видалити активне замовлення — тільки скасувати
        if (order.getStatus() == DeliveryStatus.IN_PROGRESS) {
            throw new ConflictOperationException(
                "Неможливо видалити замовлення зі статусом IN_PROGRESS. " +
                "Спочатку скасуйте замовлення (статус CANCELLED)");
        }
        orderRepository.delete(order);
    }

    public DeliveryOrderResponse assignCourier(Long orderId, Long courierId) {
        DeliveryOrder order = getOrderOrThrow(orderId);
        // БП-2: кур'єр повинен існувати
        Courier courier = courierRepository.findById(courierId)
            .orElseThrow(() -> new ResourceNotFoundException("Кур'єр", courierId));

        // БП-3: кур'єр не може бути доданий двічі до одного замовлення
        if (order.getCouriers().contains(courier)) {
            throw new ConflictOperationException(
                "Кур'єр id=" + courierId + " вже призначений до замовлення id=" + orderId);
        }

        // БП-5: не можна призначити кур'єра до CANCELLED або DELIVERED замовлення
        if (order.getStatus() == DeliveryStatus.CANCELLED
                || order.getStatus() == DeliveryStatus.DELIVERED) {
            throw new BadRequestException(
                "Неможливо призначити кур'єра до замовлення зі статусом " + order.getStatus());
        }

        order.getCouriers().add(courier);
        return mapper.toDeliveryOrderResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<DeliveryOrderResponse> findByStatus(DeliveryStatus status) {
        return orderRepository.findByStatus(status).stream()
            .map(mapper::toDeliveryOrderResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<DeliveryOrderResponse> search(String query) {
        return orderRepository.searchByQuery(query).stream()
            .map(mapper::toDeliveryOrderResponse).toList();
    }

    @Transactional(readOnly = true)
    public long countAll() { return orderRepository.countAll(); }

    @Transactional(readOnly = true)
    public long countActive() { return orderRepository.countActive(); }

    @Transactional(readOnly = true)
    public long countCompleted() { return orderRepository.countCompleted(); }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getCouriersWorkload() {
        return courierRepository.findAll().stream()
            .map(c -> {
                long active = orderRepository.findByCourierId(c.getId()).stream()
                    .filter(o -> o.getStatus() == DeliveryStatus.IN_PROGRESS
                              || o.getStatus() == DeliveryStatus.CONFIRMED
                              || o.getStatus() == DeliveryStatus.PENDING)
                    .count();
                return Map.<String, Object>of(
                    "courierId", c.getId(),
                    "firstName", c.getFirstName(),
                    "lastName",  c.getLastName(),
                    "vehicleType", c.getVehicleType(),
                    "activeOrders", active
                );
            }).toList();
    }

    // ── Helpers ──────────────────────────────────────────────
    public DeliveryOrder getOrderOrThrow(Long id) {
        return orderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Замовлення", id));
    }

    /** БП-5: перехід статусів тільки вперед або скасування */
    private void validateStatusTransition(DeliveryStatus current, DeliveryStatus next) {
        if (current == DeliveryStatus.DELIVERED && next != DeliveryStatus.DELIVERED) {
            throw new BadRequestException(
                "Неможливо змінити статус доставленого замовлення");
        }
        if (current == DeliveryStatus.CANCELLED && next != DeliveryStatus.CANCELLED) {
            throw new BadRequestException(
                "Неможливо змінити статус скасованого замовлення");
        }
    }
}
