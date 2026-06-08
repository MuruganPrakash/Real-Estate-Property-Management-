package com.realestate.leasetenant.dto;

public class OccupancyReportDTO {

    private String propertyName;
    private int totalUnits;
    private int occupiedUnits;
    private int availableUnits;

    public double getOccupancyRate() {
        return totalUnits == 0 ? 0 : (occupiedUnits * 100.0 / totalUnits);
    }

	public String getPropertyName() {
		return propertyName;
	}

	public void setPropertyName(String propertyName) {
		this.propertyName = propertyName;
	}

	public int getTotalUnits() {
		return totalUnits;
	}

	public void setTotalUnits(int totalUnits) {
		this.totalUnits = totalUnits;
	}

	public int getOccupiedUnits() {
		return occupiedUnits;
	}

	public void setOccupiedUnits(int occupiedUnits) {
		this.occupiedUnits = occupiedUnits;
	}

	public int getAvailableUnits() {
		return availableUnits;
	}

	public void setAvailableUnits(int availableUnits) {
		this.availableUnits = availableUnits;
	}

    // Getters & Setters
}