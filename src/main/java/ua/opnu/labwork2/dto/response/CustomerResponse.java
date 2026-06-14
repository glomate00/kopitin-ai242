package ua.opnu.labwork2.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Інформація про клієнта")
public class CustomerResponse {

    @Schema(description = "Унікальний ідентифікатор клієнта", example = "1")
    private Long id;

    @Schema(description = "Ім'я клієнта", example = "Олег")
    private String firstName;

    @Schema(description = "Прізвище клієнта", example = "Сидоренко")
    private String lastName;

    @Schema(description = "Електронна адреса клієнта", example = "oleg@example.com")
    private String email;

    @Schema(description = "Номер телефону клієнта", example = "+380501112233")
    private String phone;

    public CustomerResponse() {}

    public CustomerResponse(Long id, String firstName, String lastName, String email, String phone) {
        this.id = id; this.firstName = firstName; this.lastName = lastName;
        this.email = email; this.phone = phone;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
