package com.example.monitoring.dto;

public class HourlyEnergyDTO {
    private String hour;
    private double totalEnergy;

    public HourlyEnergyDTO(String hour, double totalEnergy) {
        this.hour = hour;
        this.totalEnergy = totalEnergy;
    }

    public String getHour() { return hour; }
    public double getTotalEnergy() { return totalEnergy; }
}
