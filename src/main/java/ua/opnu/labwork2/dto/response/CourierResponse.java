package ua.opnu.labwork2.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Інформація про кур'єра")
public class CourierResponse {

    @Schema(description = "Унікальний ідентифікатор кур'єра", example = "1")
    private Long id;

    @Schema(description = "Ім'я кур'єра", example = "Іван")
    private String firstName;

    @Schema(description = "Прізвище кур'єра", example = "Петренко")
    private String lastName;

    @Schema(description = "Номер телефону кур'єра", example = "+380991234567")
    private String phone;

    @Schema(description = "Тип транспортного засобу", example = "bicycle")
    private String vehicleType;

    public CourierResponse() {}

    public CourierResponse(Long id, String firstName, String lastName, String phone, String vehicleType) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.vehicleType = vehicleType;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
}
