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
import ua.opnu.labwork2.dto.request.ProductCreateRequest;
import ua.opnu.labwork2.dto.request.ProductUpdateRequest;
import ua.opnu.labwork2.dto.response.ApiErrorResponse;
import ua.opnu.labwork2.dto.response.ProductResponse;
import ua.opnu.labwork2.service.ProductService;

import java.util.List;

@RestController
@RequestMapping("/products")
@Tag(
    name = "Управління товарами",
    description = "API для ведення каталогу товарів. " +
                  "Кожен товар має назву, опис та вагу (вага >= 0). " +
                  "Товари можуть входити до кількох замовлень через позиції (OrderItem)."
)
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @Operation(summary = "Додати новий товар",
        description = "Створює товар у каталозі. Вага повинна бути >= 0. " +
                      "Опис — від 10 до 2000 символів.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Товар створено",
            content = @Content(schema = @Schema(implementation = ProductResponse.class))),
        @ApiResponse(responseCode = "400", description = "Помилка валідації",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(request));
    }

    @Operation(summary = "Отримати список усіх товарів",
        description = "Повертає повний каталог товарів.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список товарів",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProductResponse.class))))
    })
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        return ResponseEntity.ok(productService.findAll());
    }

    @Operation(summary = "Отримати товар за ID",
        description = "Повертає детальну інформацію про товар.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Товар знайдено",
            content = @Content(schema = @Schema(implementation = ProductResponse.class))),
        @ApiResponse(responseCode = "404", description = "Товар не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(
            @Parameter(description = "ID товару", example = "1", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    @Operation(summary = "Оновити товар",
        description = "Оновлює назву, опис та вагу товару.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Товар оновлено",
            content = @Content(schema = @Schema(implementation = ProductResponse.class))),
        @ApiResponse(responseCode = "400", description = "Помилка валідації",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Товар не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @Parameter(description = "ID товару", example = "1", required = true) @PathVariable Long id,
            @Valid @RequestBody ProductUpdateRequest request) {
        return ResponseEntity.ok(productService.update(id, request));
    }

    @Operation(summary = "Видалити товар",
        description = "Видаляє товар з каталогу.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Товар видалено"),
        @ApiResponse(responseCode = "404", description = "Товар не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @Parameter(description = "ID товару", example = "1", required = true) @PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Отримати товари замовлення",
        description = "Повертає список товарів що входять до конкретного замовлення.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список товарів замовлення",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProductResponse.class)))),
        @ApiResponse(responseCode = "404", description = "Замовлення не знайдено",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<ProductResponse>> getProductsByOrder(
            @Parameter(description = "ID замовлення", example = "1", required = true) @PathVariable Long orderId) {
        return ResponseEntity.ok(productService.findByOrderId(orderId));
    }
}
