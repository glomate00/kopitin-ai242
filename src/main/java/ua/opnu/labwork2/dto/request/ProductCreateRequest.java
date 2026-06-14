package ua.opnu.labwork2.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Дані для додавання нового товару до каталогу")
public class ProductCreateRequest {

    @Schema(description = "Назва товару", example = "Ноутбук Dell XPS 15",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Назва товару є обов'язковою")
    @Size(min = 2, max = 150, message = "Назва товару повинна містити від 2 до 150 символів")
    private String name;

    @Schema(description = "Детальний опис товару (від 10 до 2000 символів)",
            example = "Потужний ноутбук для роботи та навчання з процесором Intel Core i7",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Опис товару є обов'язковим")
    @Size(min = 10, max = 2000, message = "Опис товару повинен містити від 10 до 2000 символів")
    private String description;

    @Schema(description = "Вага товару в кілограмах. Повинна бути >= 0",
            example = "2.1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Вага товару є обов'язковою")
    @DecimalMin(value = "0.0", message = "Вага товару повинна бути більшою або рівною 0")
    private Double weight;

    public ProductCreateRequest() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }
}
