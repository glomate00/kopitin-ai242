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
import ua.opnu.labwork2.dto.request.CustomerCreateRequest;
import ua.opnu.labwork2.dto.request.CustomerUpdateRequest;
import ua.opnu.labwork2.dto.response.ApiErrorResponse;
import ua.opnu.labwork2.dto.response.CustomerResponse;
import ua.opnu.labwork2.dto.response.DeliveryOrderResponse;
import ua.opnu.labwork2.service.CustomerService;

import java.util.List;

@RestController
@RequestMapping("/customers")
@Tag(
    name = "Управління клієнтами",
    description = "API для роботи з клієнтами системи доставки. " +
                  "Email клієнта є унікальним ідентифікатором. " +
                  "Клієнта неможливо видалити, якщо він має активні замовлення. " +
                  "Також доступна можливість перегляду всієї історії замовлень клієнта."
)
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @Operation(summary = "Створити нового клієнта",
        description = "Реєструє нового клієнта. Email повинен бути унікальним і відповідати формату. " +
                      "При дублюванні email повертається 409 Conflict.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Клієнта створено",
            content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
        @ApiResponse(responseCode = "400", description = "Помилка валідації (некоректний email, коротке ім'я тощо)",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Клієнт з таким email вже існує",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CustomerCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.create(request));
    }

    @Operation(summary = "Отримати список усіх клієнтів",
        description = "Повертає список усіх зареєстрованих клієнтів.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список клієнтів",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = CustomerResponse.class))))
    })
    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        return ResponseEntity.ok(customerService.findAll());
    }

    @Operation(summary = "Отримати клієнта за ID",
        description = "Повертає детальну інформацію про клієнта.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Клієнта знайдено",
            content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
        @ApiResponse(responseCode = "404", description = "Клієнта не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(
            @Parameter(description = "ID клієнта", example = "1", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(customerService.findById(id));
    }

    @Operation(summary = "Оновити дані клієнта",
        description = "Оновлює інформацію про клієнта. " +
                      "Якщо новий email вже використовується іншим клієнтом — 409 Conflict.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Дані клієнта оновлено",
            content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
        @ApiResponse(responseCode = "400", description = "Помилка валідації",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Клієнта не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Email вже використовується",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @Parameter(description = "ID клієнта", example = "1", required = true) @PathVariable Long id,
            @Valid @RequestBody CustomerUpdateRequest request) {
        return ResponseEntity.ok(customerService.update(id, request));
    }

    @Operation(summary = "Видалити клієнта",
        description = "Видаляє клієнта із системи. " +
                      "Заборонено якщо клієнт має активні замовлення (PENDING/CONFIRMED/IN_PROGRESS).")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Клієнта видалено"),
        @ApiResponse(responseCode = "404", description = "Клієнта не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Є активні замовлення — видалення заборонено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(
            @Parameter(description = "ID клієнта", example = "1", required = true) @PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Отримати замовлення клієнта",
        description = "Повертає повну історію замовлень клієнта з вказаним ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список замовлень клієнта",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = DeliveryOrderResponse.class)))),
        @ApiResponse(responseCode = "404", description = "Клієнта не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}/orders")
    public ResponseEntity<List<DeliveryOrderResponse>> getCustomerOrders(
            @Parameter(description = "ID клієнта", example = "1", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(customerService.findOrdersByCustomer(id));
    }
}
