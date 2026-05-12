package com.example.vehicleidentification;

import java.time.LocalDate;

public class Claim {
    private int claimId;
    private int policyId;
    private String policyNumber;
    private String vehicleName;
    private int registrationNumber;
    private LocalDate claimDate;
    private int claimAmount;
    private String status; // pending, Approved, Rejected
    private String statusDisplay; // Formatted with emoji

    public Claim() {}

    public Claim(int claimId, int policyId, String policyNumber, String vehicleName,
                 int registrationNumber, LocalDate claimDate, int claimAmount,
                 String status, String statusDisplay) {
        this.claimId = claimId;
        this.policyId = policyId;
        this.policyNumber = policyNumber;
        this.vehicleName = vehicleName;
        this.registrationNumber = registrationNumber;
        this.claimDate = claimDate;
        this.claimAmount = claimAmount;
        this.status = status;
        this.statusDisplay = statusDisplay;
    }

    // Getters & Setters
    public int getClaimId() { return claimId; }
    public void setClaimId(int claimId) { this.claimId = claimId; }
    public int getPolicyId() { return policyId; }
    public void setPolicyId(int policyId) { this.policyId = policyId; }
    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }
    public String getVehicleName() { return vehicleName; }
    public void setVehicleName(String vehicleName) { this.vehicleName = vehicleName; }
    public int getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(int registrationNumber) { this.registrationNumber = registrationNumber; }
    public LocalDate getClaimDate() { return claimDate; }
    public void setClaimDate(LocalDate claimDate) { this.claimDate = claimDate; }
    public int getClaimAmount() { return claimAmount; }
    public void setClaimAmount(int claimAmount) { this.claimAmount = claimAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getStatusDisplay() { return statusDisplay; }
    public void setStatusDisplay(String statusDisplay) { this.statusDisplay = statusDisplay; }

    @Override
    public String toString() {
        return statusDisplay + " - $" + claimAmount + " (" + claimDate + ")";
    }
}