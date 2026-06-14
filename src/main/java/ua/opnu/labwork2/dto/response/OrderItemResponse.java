package ua.opnu.labwork2.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Інформація про позицію замовлення (товар у замовленні)")
public class OrderItemResponse {

    @Schema(description = "Унікальний ідентифікатор позиції", example = "1")
    private Long id;

    @Schema(description = "Кількість одиниць товару", example = "3")
    private Integer quantity;

    @Schema(description = "ID замовлення до якого належить позиція", example = "1")
    private Long orderId;

    @Schema(description = "Деталі товару в позиції")
    private ProductResponse product;

    public OrderItemResponse() {}

    public OrderItemResponse(Long id, Integer quantity, Long orderId, ProductResponse product) {
        this.id = id; this.quantity = quantity; this.orderId = orderId; this.product = product;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public ProductResponse getProduct() { return product; }
    public void setProduct(ProductResponse product) { this.product = product; }
}
