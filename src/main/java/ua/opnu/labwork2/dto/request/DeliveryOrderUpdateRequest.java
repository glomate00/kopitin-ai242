package ua.opnu.labwork2.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ua.opnu.labwork2.enums.DeliveryStatus;

import java.time.LocalDateTime;

@Schema(description = "Дані для оновлення замовлення на доставку")
public class DeliveryOrderUpdateRequest {

    @Schema(description = "Нова дата та час замовлення", example = "2025-06-01T10:00:00",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Дата замовлення є обов'язковою")
    private LocalDateTime orderDate;

    @Schema(description = "Новий статус. Перехід лише вперед: DELIVERED та CANCELLED є фінальними",
            example = "CONFIRMED", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Статус замовлення є обов'язковим")
    private DeliveryStatus status;

    @Schema(description = "Нова адреса доставки", example = "вул. Пушкінська, 5, Одеса",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Адреса доставки є обов'язковою")
    @Size(min = 2, max = 150, message = "Адреса доставки повинна містити від 2 до 150 символів")
    private String deliveryAddress;

    public DeliveryOrderUpdateRequest() {}

    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    public DeliveryStatus getStatus() { return status; }
    public void setStatus(DeliveryStatus status) { this.status = status; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
}
