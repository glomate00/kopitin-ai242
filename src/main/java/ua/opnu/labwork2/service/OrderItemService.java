package ua.opnu.labwork2.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.opnu.labwork2.dto.request.OrderItemCreateRequest;
import ua.opnu.labwork2.dto.request.OrderItemUpdateRequest;
import ua.opnu.labwork2.dto.response.OrderItemResponse;
import ua.opnu.labwork2.entity.DeliveryOrder;
import ua.opnu.labwork2.entity.OrderItem;
import ua.opnu.labwork2.entity.Product;
import ua.opnu.labwork2.enums.DeliveryStatus;
import ua.opnu.labwork2.exception.BadRequestException;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.mapper.EntityMapper;
import ua.opnu.labwork2.repository.DeliveryOrderRepository;
import ua.opnu.labwork2.repository.OrderItemRepository;
import ua.opnu.labwork2.repository.ProductRepository;

import java.util.List;

@Service
@Transactional
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final DeliveryOrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final EntityMapper mapper;

    public OrderItemService(OrderItemRepository orderItemRepository,
                            DeliveryOrderRepository orderRepository,
                            ProductRepository productRepository,
                            EntityMapper mapper) {
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.mapper = mapper;
    }

    public OrderItemResponse create(OrderItemCreateRequest request, Long orderId, Long productId) {
        // БП-2: замовлення та товар повинні існувати
        DeliveryOrder order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Замовлення", orderId));
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ResourceNotFoundException("Товар", productId));

        // БП-3: не можна додати той самий товар до одного замовлення двічі
        if (orderItemRepository.existsByOrderIdAndProductId(orderId, productId)) {
            throw new ConflictOperationException(
                "Товар id=" + productId + " вже додано до замовлення id=" + orderId +
                ". Оновіть кількість через PUT /order-items/{id}");
        }

        // БП-5: не можна додавати товари до скасованого або доставленого замовлення
        if (order.getStatus() == DeliveryStatus.CANCELLED
                || order.getStatus() == DeliveryStatus.DELIVERED) {
            throw new BadRequestException(
                "Неможливо додати товар до замовлення зі статусом " + order.getStatus());
        }

        OrderItem item = new OrderItem(request.getQuantity(), order, product);
        return mapper.toOrderItemResponse(orderItemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<OrderItemResponse> findAll() {
        return orderItemRepository.findAll().stream()
            .map(mapper::toOrderItemResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderItemResponse findById(Long id) {
        return mapper.toOrderItemResponse(getItemOrThrow(id));
    }

    public OrderItemResponse update(Long id, OrderItemUpdateRequest request) {
        OrderItem existing = getItemOrThrow(id);
        existing.setQuantity(request.getQuantity());
        return mapper.toOrderItemResponse(orderItemRepository.save(existing));
    }

    public void delete(Long id) {
        OrderItem item = getItemOrThrow(id);
        orderItemRepository.delete(item);
    }

    @Transactional(readOnly = true)
    public List<OrderItemResponse> findByOrderId(Long orderId) {
        // БП-2: замовлення повинно існувати
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundException("Замовлення", orderId);
        }
        return orderItemRepository.findByOrderId(orderId).stream()
            .map(mapper::toOrderItemResponse).toList();
    }

    // ── Helpers ──────────────────────────────────────────────
    private OrderItem getItemOrThrow(Long id) {
        return orderItemRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Позиція замовлення", id));
    }
}
