package ua.opnu.labwork2.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Дані для оновлення товару в каталозі")
public class ProductUpdateRequest {

    @Schema(description = "Нова назва товару", example = "Ноутбук Dell XPS 15 (оновлений)",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Назва товару є обов'язковою")
    @Size(min = 2, max = 150, message = "Назва товару повинна містити від 2 до 150 символів")
    private String name;

    @Schema(description = "Новий опис товару", example = "Оновлена версія ноутбука з покращеним охолодженням",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Опис товару є обов'язковим")
    @Size(min = 10, max = 2000, message = "Опис товару повинен містити від 10 до 2000 символів")
    private String description;

    @Schema(description = "Нова вага товару в кілограмах", example = "2.2",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Вага товару є обов'язковою")
    @DecimalMin(value = "0.0", message = "Вага товару повинна бути більшою або рівною 0")
    private Double weight;

    public ProductUpdateRequest() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }
}
