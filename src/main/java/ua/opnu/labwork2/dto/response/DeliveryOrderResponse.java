package ua.opnu.labwork2.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import ua.opnu.labwork2.enums.DeliveryStatus;

import java.time.LocalDateTime;

@Schema(description = "Інформація про замовлення на доставку")
public class DeliveryOrderResponse {

    @Schema(description = "Унікальний ідентифікатор замовлення", example = "1")
    private Long id;

    @Schema(description = "Дата та час створення замовлення", example = "2025-06-01T10:00:00")
    private LocalDateTime orderDate;

    @Schema(description = "Поточний статус замовлення", example = "PENDING")
    private DeliveryStatus status;

    @Schema(description = "Адреса доставки", example = "вул. Дерибасівська, 1, Одеса")
    private String deliveryAddress;

    @Schema(description = "Клієнт якому належить замовлення")
    private CustomerResponse customer;

    public DeliveryOrderResponse() {}

    public DeliveryOrderResponse(Long id, LocalDateTime orderDate, DeliveryStatus status,
                                  String deliveryAddress, CustomerResponse customer) {
        this.id = id; this.orderDate = orderDate; this.status = status;
        this.deliveryAddress = deliveryAddress; this.customer = customer;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    public DeliveryStatus getStatus() { return status; }
    public void setStatus(DeliveryStatus status) { this.status = status; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public CustomerResponse getCustomer() { return customer; }
    public void setCustomer(CustomerResponse customer) { this.customer = customer; }
}
