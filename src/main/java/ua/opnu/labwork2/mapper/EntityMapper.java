package ua.opnu.labwork2.mapper;

import org.springframework.stereotype.Component;
import ua.opnu.labwork2.dto.response.*;
import ua.opnu.labwork2.entity.*;

@Component
public class EntityMapper {

    // ── Courier ──────────────────────────────────────────────
    public CourierResponse toCourierResponse(Courier courier) {
        return new CourierResponse(
            courier.getId(),
            courier.getFirstName(),
            courier.getLastName(),
            courier.getPhone(),
            courier.getVehicleType()
        );
    }

    // ── Customer ─────────────────────────────────────────────
    public CustomerResponse toCustomerResponse(Customer customer) {
        return new CustomerResponse(
            customer.getId(),
            customer.getFirstName(),
            customer.getLastName(),
            customer.getEmail(),
            customer.getPhone()
        );
    }

    // ── DeliveryOrder ─────────────────────────────────────────
    public DeliveryOrderResponse toDeliveryOrderResponse(DeliveryOrder order) {
        CustomerResponse customerResponse = order.getCustomer() != null
            ? toCustomerResponse(order.getCustomer())
            : null;
        return new DeliveryOrderResponse(
            order.getId(),
            order.getOrderDate(),
            order.getStatus(),
            order.getDeliveryAddress(),
            customerResponse
        );
    }

    // ── Product ───────────────────────────────────────────────
    public ProductResponse toProductResponse(Product product) {
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getWeight()
        );
    }

    // ── OrderItem ─────────────────────────────────────────────
    public OrderItemResponse toOrderItemResponse(OrderItem item) {
        ProductResponse productResponse = item.getProduct() != null
            ? toProductResponse(item.getProduct())
            : null;
        Long orderId = item.getOrder() != null ? item.getOrder().getId() : null;
        return new OrderItemResponse(
            item.getId(),
            item.getQuantity(),
            orderId,
            productResponse
        );
    }
}
