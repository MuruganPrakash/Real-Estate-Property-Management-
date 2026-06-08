package com.realestate.leasetenant.dto;


public class MaintenanceKpiDTO {

    private long openRequests;
    private long inProgressRequests;
    private long completedRequests;
    private double averageResolutionTimeHours;
	public long getOpenRequests() {
		return openRequests;
	}
	public void setOpenRequests(long openRequests) {
		this.openRequests = openRequests;
	}
	public long getInProgressRequests() {
		return inProgressRequests;
	}
	public void setInProgressRequests(long inProgressRequests) {
		this.inProgressRequests = inProgressRequests;
	}
	public long getCompletedRequests() {
		return completedRequests;
	}
	public void setCompletedRequests(long completedRequests) {
		this.completedRequests = completedRequests;
	}
	public double getAverageResolutionTimeHours() {
		return averageResolutionTimeHours;
	}
	public void setAverageResolutionTimeHours(double averageResolutionTimeHours) {
		this.averageResolutionTimeHours = averageResolutionTimeHours;
	}

    // Getters & Setters
}
