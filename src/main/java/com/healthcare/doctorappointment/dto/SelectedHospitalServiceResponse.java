
package com.healthcare.doctorappointment.dto;

import java.math.BigDecimal;

public class SelectedHospitalServiceResponse {

    private String serviceName;
    private BigDecimal price;

    public SelectedHospitalServiceResponse(String serviceName, BigDecimal price) {
        this.serviceName = serviceName;
        this.price = price;
    }

    public String getServiceName() {
        return serviceName;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
