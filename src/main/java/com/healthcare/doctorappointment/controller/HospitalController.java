
package com.healthcare.doctorappointment.controller;

import com.healthcare.doctorappointment.dto.HospitalResponse;
import com.healthcare.doctorappointment.entity.Hospital;
import com.healthcare.doctorappointment.entity.HospitalServiceEntity;

import com.healthcare.doctorappointment.service.HospitalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hospitals")
public class HospitalController {

    private final HospitalService hospitalService;

    public HospitalController(HospitalService hospitalService) {
        this.hospitalService = hospitalService;
    }

    // GET ALL ACTIVE HOSPITALS
   
@GetMapping
public ResponseEntity<List<HospitalResponse>> getAllHospitals() {

    return ResponseEntity.ok(
            hospitalService.getAllHospitals()
    );
}


// ADMIN: GET ALL HOSPITALS (ACTIVE AND INACTIVE)
@GetMapping("/admin/all")
public ResponseEntity<List<HospitalResponse>> getAllHospitalsForAdmin() {

    return ResponseEntity.ok(
            hospitalService.getAllHospitalsForAdmin()
    );
}


    // SEARCH HOSPITALS BY CITY
    @GetMapping("/city")
    public ResponseEntity<List<Hospital>> getHospitalsByCity(
            @RequestParam String city) {

        return ResponseEntity.ok(
                hospitalService.getHospitalsByCity(city));
    }

    // SEARCH HOSPITALS BY STATE
    @GetMapping("/state")
    public ResponseEntity<List<Hospital>> getHospitalsByState(
            @RequestParam String state) {

        return ResponseEntity.ok(
                hospitalService.getHospitalsByState(state));
    }

    // ADMIN ADD NEW HOSPITAL
    @PostMapping
    public ResponseEntity<Hospital> addHospital(
            @RequestBody Hospital hospital) {

        return ResponseEntity.ok(
                hospitalService.addHospital(hospital));
    }

    // ADMIN UPDATE HOSPITAL
    @PutMapping("/{hospitalId}")
    public ResponseEntity<Hospital> updateHospital(
            @PathVariable Long hospitalId,
            @RequestBody Hospital hospital) {

        return ResponseEntity.ok(
                hospitalService.updateHospital(hospitalId, hospital));
    }

    // ADMIN ACTIVATE OR DEACTIVATE HOSPITAL
    @PutMapping("/{hospitalId}/status")
    public ResponseEntity<Map<String, String>> updateHospitalStatus(
            @PathVariable Long hospitalId,
            @RequestParam boolean active) {

        String message = hospitalService.updateHospitalStatus(
                hospitalId, active);

        return ResponseEntity.ok(
                Map.of("message", message));
    }

    // GET ACTIVE SERVICES OF A HOSPITAL
    @GetMapping("/{hospitalId}/services")
    public ResponseEntity<List<HospitalServiceEntity>> getHospitalServices(
            @PathVariable Long hospitalId) {

        return ResponseEntity.ok(
                hospitalService.getHospitalServices(hospitalId));
    }

    // ADMIN: GET ALL HOSPITAL SERVICES (ACTIVE AND INACTIVE)
@GetMapping("/{hospitalId}/services/admin/all")
public ResponseEntity<List<HospitalServiceEntity>> getAllHospitalServicesForAdmin(
        @PathVariable Long hospitalId) {

    return ResponseEntity.ok(
            hospitalService.getAllHospitalServicesForAdmin(hospitalId)
    );
}

    // ADMIN ADD NEW HOSPITAL SERVICE
    @PostMapping("/{hospitalId}/services")
    public ResponseEntity<HospitalServiceEntity> addHospitalService(
            @PathVariable Long hospitalId,
            @RequestBody HospitalServiceEntity service) {

        return ResponseEntity.ok(
                hospitalService.addHospitalService(hospitalId, service));
    }

    // ADMIN UPDATE HOSPITAL SERVICE
    @PutMapping("/{hospitalId}/services/{serviceId}")
    public ResponseEntity<HospitalServiceEntity> updateHospitalService(
            @PathVariable Long hospitalId,
            @PathVariable Long serviceId,
            @RequestBody HospitalServiceEntity service) {

        return ResponseEntity.ok(
                hospitalService.updateHospitalService(
                        hospitalId, serviceId, service));
    }

    // ADMIN ACTIVATE OR DEACTIVATE HOSPITAL SERVICE
    @PutMapping("/{hospitalId}/services/{serviceId}/status")
    public ResponseEntity<Map<String, String>> updateHospitalServiceStatus(
            @PathVariable Long hospitalId,
            @PathVariable Long serviceId,
            @RequestParam boolean active) {

        String message = hospitalService.updateHospitalServiceStatus(
                hospitalId, serviceId, active);

        return ResponseEntity.ok(
                Map.of("message", message));
    }
}
