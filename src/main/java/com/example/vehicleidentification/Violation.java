package com.example.vehicleidentification;

import java.time.LocalDate;

public class Violation {
    private int violationId, vehicleId;
    private String vehicleName, violationType, status;
    private LocalDate violationDate;
    private int fineAmount;

    public Violation(int violationId, int vehicleId, String vehicleName, LocalDate violationDate,
                     String violationType, int fineAmount, String status) {
        this.violationId = violationId;
        this.vehicleId = vehicleId;
        this.vehicleName = vehicleName;
        this.violationDate = violationDate;
        this.violationType = violationType;
        this.fineAmount = fineAmount;
        this.status = status;
    }

    // Getters
    public int getViolationId() { return violationId; }
    public int getVehicleId() { return vehicleId; }
    public String getVehicleName() { return vehicleName; }
    public LocalDate getViolationDate() { return violationDate; }
    public String getViolationType() { return violationType; }
    public int getFineAmount() { return fineAmount; }
    public String getStatus() { return status; }

    // Optional but recommended: helps with debugging & ComboBox display
    @Override
    public String toString() {
        return violationType + " - $" + fineAmount + " (" + status + ")";
    }
}