package com.example.vehicleidentification;

import java.time.LocalDate;

public class PoliceReport {
    private int reportId, vehicleId;
    private String vehicleName, reportType, description, officerName;
    private LocalDate reportDate;

    public PoliceReport(int reportId, int vehicleId, String vehicleName, LocalDate reportDate,
                        String reportType, String description, String officerName) {
        this.reportId = reportId; this.vehicleId = vehicleId; this.vehicleName = vehicleName;
        this.reportDate = reportDate; this.reportType = reportType;
        this.description = description; this.officerName = officerName;
    }

    public int getReportId() { return reportId; }
    public int getVehicleId() { return vehicleId; }
    public String getVehicleName() { return vehicleName; }
    public LocalDate getReportDate() { return reportDate; }
    public String getReportType() { return reportType; }
    public String getDescription() { return description; }
    public String getOfficerName() { return officerName; }
}