package com.example.vehicleidentification;

import java.time.LocalDate;

public class Vehicle {
    private int vehicleId;
    private int registrationNumber;  // INT in your schema
    private String make;
    private String model;
    private LocalDate year;          // DATE in your schema
    private Integer ownerId;
    private String ownerName;        // Joined from customer

    public Vehicle() {}

    public Vehicle(int vehicleId, int registrationNumber, String make, String model, LocalDate year, Integer ownerId) {
        this.vehicleId = vehicleId;
        this.registrationNumber = registrationNumber;
        this.make = make;
        this.model = model;
        this.year = year;
        this.ownerId = ownerId;
    }

    // Getters and Setters
    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public int getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(int registrationNumber) { this.registrationNumber = registrationNumber; }

    public String getMake() { return make; }
    public void setMake(String make) { this.make = make; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public LocalDate getYear() { return year; }
    public void setYear(LocalDate year) { this.year = year; }

    public Integer getOwnerId() { return ownerId; }
    public void setOwnerId(Integer ownerId) { this.ownerId = ownerId; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    @Override
    public String toString() {
        return (year != null ? year.getYear() : "????") + " " + make + " " + model + " (Reg: " + registrationNumber + ")";
    }
}