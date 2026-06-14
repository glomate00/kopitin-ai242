package ua.opnu.labwork2.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.opnu.labwork2.dto.request.OrderItemCreateRequest;
import ua.opnu.labwork2.dto.request.OrderItemUpdateRequest;
import ua.opnu.labwork2.dto.response.ApiErrorResponse;
import ua.opnu.labwork2.dto.response.OrderItemResponse;
import ua.opnu.labwork2.service.OrderItemService;

import java.util.List;

@RestController
@Tag(
    name = "Управління позиціями замовлень",
    description = "API для управління позиціями замовлень — зв'язком між замовленнями та товарами. " +
                  "Один і той самий товар не може бути доданий двічі до одного замовлення. " +
                  "Не можна додавати позиції до скасованих або доставлених замовлень."
)
public class OrderItemController {

    private final OrderItemService orderItemService;

    public OrderItemController(OrderItemService orderItemService) {
        this.orderItemService = orderItemService;
    }

    @Operation(summary = "Додати товар до замовлення",
        description = "Створює позицію замовлення. ID замовлення та товару передаються як query-параметри. " +
                      "Кількість повинна бути >= 1. " +
                      "Той самий товар не можна додати двічі до одного замовлення (409). " +
                      "Заборонено для CANCELLED та DELIVERED замовлень (400).")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Позицію додано",
            content = @Content(schema = @Schema(implementation = OrderItemResponse.class))),
        @ApiResponse(responseCode = "400", description = "Некоректні дані або замовлення в фінальному стані",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Замовлення або товар не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Товар вже додано до цього замовлення",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/order-items")
    public ResponseEntity<OrderItemResponse> createOrderItem(
            @Valid @RequestBody OrderItemCreateRequest request,
            @Parameter(description = "ID замовлення", example = "1", required = true) @RequestParam Long orderId,
            @Parameter(description = "ID товару", example = "1", required = true) @RequestParam Long productId) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(orderItemService.create(request, orderId, productId));
    }

    @Operation(summary = "Отримати всі позиції замовлень",
        description = "Повертає повний список позицій з інформацією про товари та замовлення.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список позицій",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = OrderItemResponse.class))))
    })
    @GetMapping("/order-items")
    public ResponseEntity<List<OrderItemResponse>> getAllOrderItems() {
        return ResponseEntity.ok(orderItemService.findAll());
    }

    @Operation(summary = "Отримати позицію за ID",
        description = "Повертає детальну інформацію про позицію замовлення.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Позицію знайдено",
            content = @Content(schema = @Schema(implementation = OrderItemResponse.class))),
        @ApiResponse(responseCode = "404", description = "Позицію не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/order-items/{id}")
    public ResponseEntity<OrderItemResponse> getOrderItemById(
            @Parameter(description = "ID позиції", example = "1", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(orderItemService.findById(id));
    }

    @Operation(summary = "Оновити кількість товару в позиції",
        description = "Змінює кількість товару у вказаній позиції замовлення. Кількість повинна бути >= 1.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Кількість оновлено",
            content = @Content(schema = @Schema(implementation = OrderItemResponse.class))),
        @ApiResponse(responseCode = "400", description = "Некоректна кількість",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Позицію не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PutMapping("/order-items/{id}")
    public ResponseEntity<OrderItemResponse> updateOrderItem(
            @Parameter(description = "ID позиції", example = "1", required = true) @PathVariable Long id,
            @Valid @RequestBody OrderItemUpdateRequest request) {
        return ResponseEntity.ok(orderItemService.update(id, request));
    }

    @Operation(summary = "Видалити позицію замовлення",
        description = "Видаляє позицію (прибирає товар із замовлення).")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Позицію видалено"),
        @ApiResponse(responseCode = "404", description = "Позицію не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/order-items/{id}")
    public ResponseEntity<Void> deleteOrderItem(
            @Parameter(description = "ID позиції", example = "1", required = true) @PathVariable Long id) {
        orderItemService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Отримати позиції замовлення",
        description = "Повертає всі позиції (товари з кількостями) конкретного замовлення.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Позиції замовлення",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = OrderItemResponse.class)))),
        @ApiResponse(responseCode = "404", description = "Замовлення не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/orders/{id}/items")
    public ResponseEntity<List<OrderItemResponse>> getItemsByOrder(
            @Parameter(description = "ID замовлення", example = "1", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(orderItemService.findByOrderId(id));
    }
}
