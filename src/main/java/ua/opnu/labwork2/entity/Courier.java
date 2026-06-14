package ua.opnu.labwork2.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "couriers")
public class Courier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "phone", nullable = false, unique = true)
    private String phone;

    @Column(name = "vehicle_type", nullable = false)
    private String vehicleType;

    @ManyToMany(mappedBy = "couriers", fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<DeliveryOrder> orders = new HashSet<>();

    public Courier() {}

    public Courier(String firstName, String lastName, String phone, String vehicleType) {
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
    public Set<DeliveryOrder> getOrders() { return orders; }
    public void setOrders(Set<DeliveryOrder> orders) { this.orders = orders; }
}
