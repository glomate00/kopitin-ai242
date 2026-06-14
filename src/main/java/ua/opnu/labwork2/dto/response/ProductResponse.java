package ua.opnu.labwork2.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Інформація про товар")
public class ProductResponse {

    @Schema(description = "Унікальний ідентифікатор товару", example = "1")
    private Long id;

    @Schema(description = "Назва товару", example = "Ноутбук Dell XPS 15")
    private String name;

    @Schema(description = "Опис товару", example = "Потужний ноутбук для роботи та навчання")
    private String description;

    @Schema(description = "Вага товару в кілограмах", example = "2.1")
    private Double weight;

    public ProductResponse() {}

    public ProductResponse(Long id, String name, String description, Double weight) {
        this.id = id; this.name = name; this.description = description; this.weight = weight;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }
}
