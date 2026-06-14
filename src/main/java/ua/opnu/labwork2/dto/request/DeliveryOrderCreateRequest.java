package ua.opnu.labwork2.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ua.opnu.labwork2.enums.DeliveryStatus;

import java.time.LocalDateTime;

@Schema(description = "Дані для створення нового замовлення на доставку")
public class DeliveryOrderCreateRequest {

    @Schema(description = "Дата та час замовлення. Не може бути більш ніж на 30 днів у майбутньому",
            example = "2025-06-01T10:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Дата замовлення є обов'язковою")
    private LocalDateTime orderDate;

    @Schema(description = "Початковий статус замовлення. CANCELLED при створенні заборонено",
            example = "PENDING", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Статус замовлення є обов'язковим")
    private DeliveryStatus status;

    @Schema(description = "Адреса доставки замовлення", example = "вул. Дерибасівська, 1, Одеса",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Адреса доставки є обов'язковою")
    @Size(min = 2, max = 150, message = "Адреса доставки повинна містити від 2 до 150 символів")
    private String deliveryAddress;

    public DeliveryOrderCreateRequest() {}

    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    public DeliveryStatus getStatus() { return status; }
    public void setStatus(DeliveryStatus status) { this.status = status; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
}
