
package com.healthcare.doctorappointment.dto;

public class AdminDashboardResponse {

    private long totalPatients;
    private long totalDoctors;
    private long totalAppointments;
    private long pendingAppointments;
    private long approvedAppointments;
    private long completedAppointments;

    public AdminDashboardResponse(
            long totalPatients,
            long totalDoctors,
            long totalAppointments,
            long pendingAppointments,
            long approvedAppointments,
            long completedAppointments) {

        this.totalPatients = totalPatients;
        this.totalDoctors = totalDoctors;
        this.totalAppointments = totalAppointments;
        this.pendingAppointments = pendingAppointments;
        this.approvedAppointments = approvedAppointments;
        this.completedAppointments = completedAppointments;
    }

    public long getTotalPatients() {
        return totalPatients;
    }

    public long getTotalDoctors() {
        return totalDoctors;
    }

    public long getTotalAppointments() {
        return totalAppointments;
    }

    public long getPendingAppointments() {
        return pendingAppointments;
    }

    public long getApprovedAppointments() {
        return approvedAppointments;
    }

    public long getCompletedAppointments() {
        return completedAppointments;
    }
}
