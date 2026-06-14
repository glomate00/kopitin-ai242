package ua.opnu.labwork2.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.opnu.labwork2.dto.response.CourierResponse;
import ua.opnu.labwork2.dto.response.CustomerResponse;
import ua.opnu.labwork2.dto.response.DeliveryOrderResponse;
import ua.opnu.labwork2.service.CourierService;
import ua.opnu.labwork2.service.CustomerService;
import ua.opnu.labwork2.service.DeliveryOrderService;

import java.util.List;

@RestController
@RequestMapping("/search")
@Tag(
    name = "Повнотекстовий пошук",
    description = "API для пошуку по основних сутностях системи. " +
                  "Пошук нечутливий до регістру та виконується по всіх текстових полях сутності."
)
public class SearchController {

    private final DeliveryOrderService orderService;
    private final CustomerService customerService;
    private final CourierService courierService;

    public SearchController(DeliveryOrderService orderService,
                            CustomerService customerService,
                            CourierService courierService) {
        this.orderService = orderService;
        this.customerService = customerService;
        this.courierService = courierService;
    }

    @Operation(summary = "Пошук замовлень",
        description = "Шукає замовлення за адресою доставки або статусом. Нечутливий до регістру.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Результати пошуку",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = DeliveryOrderResponse.class))))
    })
    @GetMapping("/orders")
    public ResponseEntity<List<DeliveryOrderResponse>> searchOrders(
            @Parameter(description = "Текст для пошуку", example = "Одеса", required = true)
            @RequestParam String query) {
        return ResponseEntity.ok(orderService.search(query));
    }

    @Operation(summary = "Пошук клієнтів",
        description = "Шукає клієнтів за ім'ям, прізвищем, email або телефоном.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Результати пошуку",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = CustomerResponse.class))))
    })
    @GetMapping("/customers")
    public ResponseEntity<List<CustomerResponse>> searchCustomers(
            @Parameter(description = "Текст для пошуку", example = "Олег", required = true)
            @RequestParam String query) {
        return ResponseEntity.ok(customerService.search(query));
    }

    @Operation(summary = "Пошук кур'єрів",
        description = "Шукає кур'єрів за ім'ям, прізвищем, телефоном або типом транспорту.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Результати пошуку",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = CourierResponse.class))))
    })
    @GetMapping("/couriers")
    public ResponseEntity<List<CourierResponse>> searchCouriers(
            @Parameter(description = "Текст для пошуку", example = "Іван", required = true)
            @RequestParam String query) {
        return ResponseEntity.ok(courierService.search(query));
    }
}
