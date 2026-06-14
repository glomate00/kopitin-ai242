package ua.opnu.labwork2.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.opnu.labwork2.dto.request.CourierCreateRequest;
import ua.opnu.labwork2.dto.request.CourierUpdateRequest;
import ua.opnu.labwork2.dto.response.CourierResponse;
import ua.opnu.labwork2.dto.response.DeliveryOrderResponse;
import ua.opnu.labwork2.entity.Courier;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.exception.DuplicateResourceException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.mapper.EntityMapper;
import ua.opnu.labwork2.repository.CourierRepository;
import ua.opnu.labwork2.repository.DeliveryOrderRepository;

import java.util.List;

@Service
@Transactional
public class CourierService {

    private final CourierRepository courierRepository;
    private final DeliveryOrderRepository orderRepository;
    private final EntityMapper mapper;

    public CourierService(CourierRepository courierRepository,
                          DeliveryOrderRepository orderRepository,
                          EntityMapper mapper) {
        this.courierRepository = courierRepository;
        this.orderRepository = orderRepository;
        this.mapper = mapper;
    }

    public CourierResponse create(CourierCreateRequest request) {
        // БП-1: унікальність телефону кур'єра
        if (courierRepository.findByPhone(request.getPhone()).isPresent()) {
            throw new DuplicateResourceException(
                "Кур'єр з телефоном '" + request.getPhone() + "' вже існує");
        }
        Courier courier = new Courier(
            request.getFirstName().strip(),
            request.getLastName().strip(),
            request.getPhone(),
            request.getVehicleType().strip()
        );
        return mapper.toCourierResponse(courierRepository.save(courier));
    }

    @Transactional(readOnly = true)
    public List<CourierResponse> findAll() {
        return courierRepository.findAll().stream()
            .map(mapper::toCourierResponse).toList();
    }

    @Transactional(readOnly = true)
    public CourierResponse findById(Long id) {
        return mapper.toCourierResponse(getCourierOrThrow(id));
    }

    public CourierResponse update(Long id, CourierUpdateRequest request) {
        Courier existing = getCourierOrThrow(id);

        // БП-1: унікальність телефону при оновленні (інший запис)
        courierRepository.findByPhone(request.getPhone())
            .filter(c -> !c.getId().equals(id))
            .ifPresent(c -> { throw new DuplicateResourceException(
                "Кур'єр з телефоном '" + request.getPhone() + "' вже існує"); });

        existing.setFirstName(request.getFirstName().strip());
        existing.setLastName(request.getLastName().strip());
        existing.setPhone(request.getPhone());
        existing.setVehicleType(request.getVehicleType().strip());
        return mapper.toCourierResponse(courierRepository.save(existing));
    }

    public void delete(Long id) {
        Courier courier = getCourierOrThrow(id);
        // БП-4: не можна видалити кур'єра, якщо він має активні замовлення
        if (orderRepository.courierHasActiveOrders(id)) {
            throw new ConflictOperationException(
                "Неможливо видалити кур'єра id=" + id + ": є активні замовлення");
        }
        courierRepository.delete(courier);
    }

    @Transactional(readOnly = true)
    public List<DeliveryOrderResponse> findOrdersByCourier(Long courierId) {
        getCourierOrThrow(courierId);
        return orderRepository.findByCourierId(courierId).stream()
            .map(mapper::toDeliveryOrderResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<CourierResponse> search(String query) {
        return courierRepository.searchByQuery(query).stream()
            .map(mapper::toCourierResponse).toList();
    }

    @Transactional(readOnly = true)
    public long count() {
        return courierRepository.countAll();
    }

    // ── Helpers ──────────────────────────────────────────────
    public Courier getCourierOrThrow(Long id) {
        return courierRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Кур'єр", id));
    }
}
