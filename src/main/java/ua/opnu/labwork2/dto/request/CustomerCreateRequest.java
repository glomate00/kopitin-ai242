package ua.opnu.labwork2.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Дані для реєстрації нового клієнта")
public class CustomerCreateRequest {

    @Schema(description = "Ім'я клієнта", example = "Олег",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Ім'я є обов'язковим")
    @Size(min = 2, max = 50, message = "Ім'я повинно містити від 2 до 50 символів")
    private String firstName;

    @Schema(description = "Прізвище клієнта", example = "Сидоренко",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Прізвище є обов'язковим")
    @Size(min = 2, max = 50, message = "Прізвище повинно містити від 2 до 50 символів")
    private String lastName;

    @Schema(description = "Унікальна електронна адреса клієнта", example = "oleg@example.com",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Email є обов'язковим")
    @Email(message = "Email повинен відповідати формату електронної пошти")
    @Size(max = 100, message = "Email не повинен перевищувати 100 символів")
    private String email;

    @Schema(description = "Номер телефону клієнта. Допустимі символи: цифри, пробіли, +",
            example = "+380501112233", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Телефон є обов'язковим")
    @Size(min = 10, max = 20, message = "Телефон повинен містити від 10 до 20 символів")
    @Pattern(regexp = "^[+\\d\\s]+$", message = "Телефон може містити лише цифри, пробіли та символ +")
    private String phone;

    public CustomerCreateRequest() {}

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
