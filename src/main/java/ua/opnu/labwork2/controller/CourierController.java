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
import ua.opnu.labwork2.dto.request.CourierCreateRequest;
import ua.opnu.labwork2.dto.request.CourierUpdateRequest;
import ua.opnu.labwork2.dto.response.ApiErrorResponse;
import ua.opnu.labwork2.dto.response.CourierResponse;
import ua.opnu.labwork2.dto.response.DeliveryOrderResponse;
import ua.opnu.labwork2.service.CourierService;

import java.util.List;

@RestController
@RequestMapping("/couriers")
@Tag(
    name = "Управління кур'єрами",
    description = "API для реєстрації, перегляду, оновлення та видалення кур'єрів, " +
                  "а також перегляду замовлень призначених конкретному кур'єру. " +
                  "Телефон кур'єра є унікальним. Кур'єра не можна видалити якщо є активні замовлення."
)
public class CourierController {

    private final CourierService courierService;

    public CourierController(CourierService courierService) {
        this.courierService = courierService;
    }

    @Operation(summary = "Зареєструвати нового кур'єра",
        description = "Створює нового кур'єра. Поле phone унікальне — якщо вже існує, повертається 409.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Кур'єра створено",
            content = @Content(schema = @Schema(implementation = CourierResponse.class))),
        @ApiResponse(responseCode = "400", description = "Помилка валідації",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Телефон вже існує",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<CourierResponse> createCourier(@Valid @RequestBody CourierCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courierService.create(request));
    }

    @Operation(summary = "Отримати список усіх кур'єрів",
        description = "Повертає повний список зареєстрованих кур'єрів.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список кур'єрів",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = CourierResponse.class))))
    })
    @GetMapping
    public ResponseEntity<List<CourierResponse>> getAllCouriers() {
        return ResponseEntity.ok(courierService.findAll());
    }

    @Operation(summary = "Отримати кур'єра за ID",
        description = "Повертає інформацію про кур'єра за його ідентифікатором.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Кур'єра знайдено",
            content = @Content(schema = @Schema(implementation = CourierResponse.class))),
        @ApiResponse(responseCode = "404", description = "Кур'єра не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<CourierResponse> getCourierById(
            @Parameter(description = "ID кур'єра", example = "1", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(courierService.findById(id));
    }

    @Operation(summary = "Оновити дані кур'єра",
        description = "Оновлює поля кур'єра. Якщо новий телефон вже зайнятий іншим кур'єром — 409.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Дані оновлено",
            content = @Content(schema = @Schema(implementation = CourierResponse.class))),
        @ApiResponse(responseCode = "400", description = "Помилка валідації",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Кур'єра не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Телефон вже використовується",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<CourierResponse> updateCourier(
            @Parameter(description = "ID кур'єра", example = "1", required = true) @PathVariable Long id,
            @Valid @RequestBody CourierUpdateRequest request) {
        return ResponseEntity.ok(courierService.update(id, request));
    }

    @Operation(summary = "Видалити кур'єра",
        description = "Видаляє кур'єра. Заборонено якщо є активні замовлення (PENDING/CONFIRMED/IN_PROGRESS).")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Кур'єра видалено"),
        @ApiResponse(responseCode = "404", description = "Кур'єра не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Є активні замовлення",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourier(
            @Parameter(description = "ID кур'єра", example = "1", required = true) @PathVariable Long id) {
        courierService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Отримати замовлення кур'єра",
        description = "Повертає всі замовлення призначені кур'єру з вказаним ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список замовлень кур'єра",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = DeliveryOrderResponse.class)))),
        @ApiResponse(responseCode = "404", description = "Кур'єра не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}/orders")
    public ResponseEntity<List<DeliveryOrderResponse>> getCourierOrders(
            @Parameter(description = "ID кур'єра", example = "1", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(courierService.findOrdersByCourier(id));
    }
}
