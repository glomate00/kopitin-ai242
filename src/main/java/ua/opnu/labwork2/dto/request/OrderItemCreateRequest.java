package ua.opnu.labwork2.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Дані для додавання товару до замовлення")
public class OrderItemCreateRequest {

    @Schema(description = "Кількість одиниць товару. Повинна бути >= 1",
            example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Кількість є обов'язковою")
    @Min(value = 1, message = "Кількість повинна бути більшою за 0")
    private Integer quantity;

    public OrderItemCreateRequest() {}

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
