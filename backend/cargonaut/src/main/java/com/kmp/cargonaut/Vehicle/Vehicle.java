package com.kmp.cargonaut.Vehicle;

import com.kmp.cargonaut.User.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class Vehicle {

    /*NOTES:

     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long ID;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank(message = "Brand is mandatory.")
    @NotEmpty(message = "Brand cannot be empty.")
    @Size(min = 2, max = 50, message = "Brand must be between 2 and 50 characters.")
    private String brand;
    @NotBlank(message = "Model is mandatory.")
    @NotEmpty(message = "Model cannot be empty.")
    @Size(min = 1, max = 50, message = "Model must be between 1 and 50 characters.")
    private String model;
    @NotNull(message = "Vehicle weight is mandatory.")
    @DecimalMin(value = "0.1", message = "Vehicle weight must be at least 0.1 kg.")
    @DecimalMax(value = "10000", message = "Vehicle weight must not exceed 10,000 kg.")
    private double vehicleWeight; // in Kg
    @NotNull(message = "Area is mandatory.")
    @DecimalMin(value = "0.1", message = "Area must be at least 0.1 m².")
    @DecimalMax(value = "100", message = "Area must not exceed 100 m².")
    private double area; // in m²
    @NotNull(message = "Maximum cargo weight is mandatory.")
    @DecimalMin(value = "0", message = "Maximum cargo weight must be non-negative.")
    @DecimalMax(value = "20000", message = "Maximum cargo weight must not exceed 20,000 kg.")
    private double maxCargoWeight; // in Kg
    @NotNull(message = "Cooling status is mandatory.")
    private boolean cooling;
    @NotNull(message = "Maximum number of passengers is mandatory.")
    @Min(value = 1, message = "Maximum number of passengers must be at least 1.")
    @Max(value = 100, message = "Maximum number of passengers must not exceed 100.")
    private int maxNumberOfPeople;
    @NotNull(message = "Other field must be declared.")
    @Size(max = 5000, message = "Other field must not exceed 5000 characters.")
    private String other;

    public Vehicle(String brand, String model, double vehicleWeight, double area, double maxCargoWeight, boolean cooling, int maxNumberOfPeople, String other, User user) {
        this.brand = brand;
        this.model = model;
        this.vehicleWeight = vehicleWeight;
        this.area = area;
        this.maxCargoWeight = maxCargoWeight;
        this.cooling = cooling;
        this.maxNumberOfPeople = maxNumberOfPeople;
        this.other = other;
        this.user = user;
    }

    public Vehicle() {
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String make) {
        this.brand = make;
    }

    public void setID(long ID) {
        this.ID = ID;
    }

    // Standard Getter/Setter
    public long getID() {
        return ID;
    }

    public String getModel() {
        return model;
    }

    public double getVehicleWeight() {
        return vehicleWeight;
    }

    public double getArea() {
        return area;
    }

    public double getMaxCargoWeight() {
        return maxCargoWeight;
    }

    public boolean getCooling() {
        return cooling;
    }

    public int getMaxNumberOfPeople() {
        return maxNumberOfPeople;
    }

    public String getOther() {
        return other;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public void setVehicleWeight(double vehicleWeight) {
        this.vehicleWeight = vehicleWeight;
    }

    public void setArea(double area) {
        this.area = area;
    }

    public void setMaxCargoWeight(double maxCargoWeight) {
        this.maxCargoWeight = maxCargoWeight;
    }

    public void setCooling(boolean cooling) {
        this.cooling = cooling;
    }

    public void setMaxNumberOfPeople(int maxNumberOfPeople) {
        this.maxNumberOfPeople = maxNumberOfPeople;
    }

    public void setOther(String other) {
        this.other = other;
    }
}
