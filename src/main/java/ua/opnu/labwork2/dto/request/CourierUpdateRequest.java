package ua.opnu.labwork2.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Дані для оновлення інформації про кур'єра")
public class CourierUpdateRequest {

    @Schema(description = "Нове ім'я кур'єра", example = "Іван",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Ім'я є обов'язковим")
    @Size(min = 2, max = 50, message = "Ім'я повинно містити від 2 до 50 символів")
    private String firstName;

    @Schema(description = "Нове прізвище кур'єра", example = "Петренко",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Прізвище є обов'язковим")
    @Size(min = 2, max = 50, message = "Прізвище повинно містити від 2 до 50 символів")
    private String lastName;

    @Schema(description = "Новий унікальний номер телефону", example = "+380991234567",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Телефон є обов'язковим")
    @Size(min = 10, max = 20, message = "Телефон повинен містити від 10 до 20 символів")
    @Pattern(regexp = "^[+\\d\\s]+$", message = "Телефон може містити лише цифри, пробіли та символ +")
    private String phone;

    @Schema(description = "Новий тип транспортного засобу", example = "motorcycle",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Тип транспорту є обов'язковим")
    @Size(min = 2, max = 150, message = "Тип транспорту повинен містити від 2 до 150 символів")
    private String vehicleType;

    public CourierUpdateRequest() {}

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
}
