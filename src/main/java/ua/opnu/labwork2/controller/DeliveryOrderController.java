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
import ua.opnu.labwork2.dto.request.DeliveryOrderCreateRequest;
import ua.opnu.labwork2.dto.request.DeliveryOrderUpdateRequest;
import ua.opnu.labwork2.dto.response.ApiErrorResponse;
import ua.opnu.labwork2.dto.response.DeliveryOrderResponse;
import ua.opnu.labwork2.enums.DeliveryStatus;
import ua.opnu.labwork2.service.DeliveryOrderService;

import java.util.List;

@RestController
@RequestMapping("/orders")
@Tag(
    name = "Управління замовленнями на доставку",
    description = "API для створення та управління замовленнями на доставку товарів. " +
                  "Підтримує відстеження статусу (PENDING → CONFIRMED → IN_PROGRESS → DELIVERED або CANCELLED). " +
                  "Статус може змінюватись лише вперед: DELIVERED та CANCELLED є фінальними. " +
                  "Нове замовлення не може мати статус CANCELLED. " +
                  "Дата замовлення не може перевищувати поточну дату більш ніж на 30 днів."
)
public class DeliveryOrderController {

    private final DeliveryOrderService orderService;

    public DeliveryOrderController(DeliveryOrderService orderService) {
        this.orderService = orderService;
    }

    @Operation(summary = "Створити нове замовлення",
        description = "Створює замовлення на доставку для клієнта. " +
                      "ID клієнта передається як query-параметр `customerId`. " +
                      "Статус CANCELLED при створенні заборонено. " +
                      "Дата не може бути більш ніж на 30 днів у майбутньому.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Замовлення створено",
            content = @Content(schema = @Schema(implementation = DeliveryOrderResponse.class))),
        @ApiResponse(responseCode = "400", description = "Некоректні дані або бізнес-правило порушено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Клієнта не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<DeliveryOrderResponse> createOrder(
            @Valid @RequestBody DeliveryOrderCreateRequest request,
            @Parameter(description = "ID клієнта якому належить замовлення", example = "1", required = true)
            @RequestParam Long customerId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.create(request, customerId));
    }

    @Operation(summary = "Отримати список усіх замовлень",
        description = "Повертає список усіх замовлень разом з інформацією про клієнтів.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список замовлень",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = DeliveryOrderResponse.class))))
    })
    @GetMapping
    public ResponseEntity<List<DeliveryOrderResponse>> getAllOrders() {
        return ResponseEntity.ok(orderService.findAll());
    }

    @Operation(summary = "Отримати замовлення за ID",
        description = "Повертає детальну інформацію про замовлення та клієнта.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Замовлення знайдено",
            content = @Content(schema = @Schema(implementation = DeliveryOrderResponse.class))),
        @ApiResponse(responseCode = "404", description = "Замовлення не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<DeliveryOrderResponse> getOrderById(
            @Parameter(description = "ID замовлення", example = "1", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(orderService.findById(id));
    }

    @Operation(summary = "Оновити замовлення",
        description = "Оновлює поля замовлення. " +
                      "Перехід статусу дозволений лише вперед. DELIVERED і CANCELLED — фінальні стани.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Замовлення оновлено",
            content = @Content(schema = @Schema(implementation = DeliveryOrderResponse.class))),
        @ApiResponse(responseCode = "400", description = "Некоректний перехід статусу або дані",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Замовлення або клієнта не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<DeliveryOrderResponse> updateOrder(
            @Parameter(description = "ID замовлення", example = "1", required = true) @PathVariable Long id,
            @Valid @RequestBody DeliveryOrderUpdateRequest request,
            @Parameter(description = "Новий ID клієнта (необов'язково)", example = "2")
            @RequestParam(required = false) Long customerId) {
        return ResponseEntity.ok(orderService.update(id, request, customerId));
    }

    @Operation(summary = "Видалити замовлення",
        description = "Видаляє замовлення. Заборонено видаляти замовлення зі статусом IN_PROGRESS.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Замовлення видалено"),
        @ApiResponse(responseCode = "404", description = "Замовлення не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Замовлення в процесі доставки — не можна видалити",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(
            @Parameter(description = "ID замовлення", example = "1", required = true) @PathVariable Long id) {
        orderService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Отримати замовлення за статусом",
        description = "Фільтрує замовлення за статусом: PENDING, CONFIRMED, IN_PROGRESS, DELIVERED, CANCELLED.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список замовлень з вказаним статусом",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = DeliveryOrderResponse.class)))),
        @ApiResponse(responseCode = "400", description = "Некоректний статус",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/status/{status}")
    public ResponseEntity<List<DeliveryOrderResponse>> getOrdersByStatus(
            @Parameter(description = "Статус замовлення", example = "PENDING", required = true,
                       schema = @Schema(implementation = DeliveryStatus.class))
            @PathVariable DeliveryStatus status) {
        return ResponseEntity.ok(orderService.findByStatus(status));
    }

    @Operation(summary = "Призначити кур'єра до замовлення",
        description = "Додає кур'єра до замовлення. " +
                      "Один кур'єр не може бути призначений двічі до одного замовлення. " +
                      "Заборонено для замовлень зі статусом CANCELLED або DELIVERED.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Кур'єра призначено",
            content = @Content(schema = @Schema(implementation = DeliveryOrderResponse.class))),
        @ApiResponse(responseCode = "400", description = "Замовлення є фінальним (DELIVERED/CANCELLED)",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Замовлення або кур'єра не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Кур'єр вже призначений до цього замовлення",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/{orderId}/couriers/{courierId}")
    public ResponseEntity<DeliveryOrderResponse> assignCourier(
            @Parameter(description = "ID замовлення", example = "1", required = true) @PathVariable Long orderId,
            @Parameter(description = "ID кур'єра", example = "1", required = true) @PathVariable Long courierId) {
        return ResponseEntity.ok(orderService.assignCourier(orderId, courierId));
    }
}
