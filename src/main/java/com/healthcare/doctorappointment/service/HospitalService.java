
package com.healthcare.doctorappointment.service;

import com.healthcare.doctorappointment.dto.HospitalResponse;
import com.healthcare.doctorappointment.entity.Hospital;
import com.healthcare.doctorappointment.entity.HospitalServiceEntity;

import com.healthcare.doctorappointment.repository.HospitalRepository;
import com.healthcare.doctorappointment.repository.HospitalServiceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HospitalService {

    private final HospitalRepository hospitalRepository;
    private final HospitalServiceRepository hospitalServiceRepository;

    public HospitalService(
            HospitalRepository hospitalRepository,
            HospitalServiceRepository hospitalServiceRepository) {

        this.hospitalRepository = hospitalRepository;
        this.hospitalServiceRepository = hospitalServiceRepository;
    }

    // GET ALL ACTIVE HOSPITALS
    

@Transactional(readOnly = true)
public List<HospitalResponse> getAllHospitals() {

    return hospitalRepository.findByActiveTrue()
            .stream()
            .map(hospital -> new HospitalResponse(
                    hospital.getId(),
                    hospital.getHospitalName(),
                    hospital.getAddress(),
                    hospital.getCity(),
                    hospital.getState(),
                    hospital.getPhoneNumber(),
                    hospital.getConsultationFee(),
                    hospital.getWebsite(),
                    hospital.isActive()
            ))
            .toList();
}


@Transactional(readOnly = true)
public List<HospitalResponse> getAllHospitalsForAdmin() {

    return hospitalRepository.findAll()
            .stream()
            .map(hospital -> new HospitalResponse(
                    hospital.getId(),
                    hospital.getHospitalName(),
                    hospital.getAddress(),
                    hospital.getCity(),
                    hospital.getState(),
                    hospital.getPhoneNumber(),
                    hospital.getConsultationFee(),
                    hospital.getWebsite(),
                    hospital.isActive()
            ))
            .toList();
}




    // SEARCH HOSPITALS BY CITY
    @Transactional(readOnly = true)
    public List<Hospital> getHospitalsByCity(String city) {

        if (city == null || city.isBlank()) {
    return hospitalRepository.findByActiveTrue();
}

        return hospitalRepository.findByActiveTrueAndCityIgnoreCase(
                city.trim());
    }

    // SEARCH HOSPITALS BY STATE
    @Transactional(readOnly = true)
    public List<Hospital> getHospitalsByState(String state) {

        if (state == null || state.isBlank()) {
    return hospitalRepository.findByActiveTrue();
}

        return hospitalRepository.findByActiveTrueAndStateIgnoreCase(
                state.trim());
    }

    // ADD NEW HOSPITAL
    @Transactional
    public Hospital addHospital(Hospital hospital) {

        hospital.setId(null);
        hospital.setActive(true);

        return hospitalRepository.save(hospital);
    }

    // UPDATE HOSPITAL DETAILS
    @Transactional
    public Hospital updateHospital(
            Long hospitalId,
            Hospital updatedHospital) {

        Hospital hospital = hospitalRepository.findById(hospitalId)
                .orElseThrow(() ->
                        new RuntimeException("Hospital not found."));

        hospital.setHospitalName(updatedHospital.getHospitalName());
        hospital.setAddress(updatedHospital.getAddress());
        hospital.setCity(updatedHospital.getCity());
        hospital.setState(updatedHospital.getState());
        hospital.setPhoneNumber(updatedHospital.getPhoneNumber());
        hospital.setConsultationFee(updatedHospital.getConsultationFee());
        hospital.setAvailableServices(updatedHospital.getAvailableServices());
        hospital.setWebsite(updatedHospital.getWebsite());

        return hospitalRepository.save(hospital);
    }

    // ACTIVATE OR DEACTIVATE HOSPITAL
    @Transactional
    public String updateHospitalStatus(Long hospitalId, boolean active) {

        Hospital hospital = hospitalRepository.findById(hospitalId)
                .orElseThrow(() ->
                        new RuntimeException("Hospital not found."));

        hospital.setActive(active);
        hospitalRepository.save(hospital);

        return active
                ? "Hospital activated successfully."
                : "Hospital deactivated successfully.";
    }

    // GET ACTIVE SERVICES OF A HOSPITAL
    @Transactional(readOnly = true)
    public List<HospitalServiceEntity> getHospitalServices(Long hospitalId) {

        return hospitalServiceRepository
                .findByHospitalIdAndActiveTrue(hospitalId);
    }


@Transactional(readOnly = true)
public List<HospitalServiceEntity> getAllHospitalServicesForAdmin(
        Long hospitalId) {

    return hospitalServiceRepository.findByHospitalId(hospitalId);
}


    // ADMIN ADD NEW HOSPITAL SERVICE
    @Transactional
    public HospitalServiceEntity addHospitalService(
            Long hospitalId,
            HospitalServiceEntity service) {

        Hospital hospital = hospitalRepository.findById(hospitalId)
                .orElseThrow(() ->
                        new RuntimeException("Hospital not found."));

        if (!hospital.isActive()) {
            throw new RuntimeException(
                    "Cannot add services to an inactive hospital.");
        }

        if (service.getServiceName() == null
                || service.getServiceName().isBlank()) {
            throw new RuntimeException("Service name is required.");
        }

        if (service.getPrice() < 0) {
            throw new RuntimeException("Service price cannot be negative.");
        }

        service.setId(null);
        service.setHospital(hospital);
        service.setActive(true);

        return hospitalServiceRepository.save(service);
    }

    // ADMIN UPDATE HOSPITAL SERVICE
    @Transactional
    public HospitalServiceEntity updateHospitalService(
            Long hospitalId,
            Long serviceId,
            HospitalServiceEntity updatedService) {

        HospitalServiceEntity service =
                hospitalServiceRepository.findById(serviceId)
                        .orElseThrow(() ->
                                new RuntimeException("Hospital service not found."));

        if (!service.getHospital().getId().equals(hospitalId)) {
            throw new RuntimeException(
                    "This service does not belong to the specified hospital.");
        }

        if (updatedService.getServiceName() == null
                || updatedService.getServiceName().isBlank()) {
            throw new RuntimeException("Service name is required.");
        }

        if (updatedService.getPrice() < 0) {
            throw new RuntimeException("Service price cannot be negative.");
        }

        service.setServiceName(updatedService.getServiceName());
        service.setDescription(updatedService.getDescription());
        service.setPrice(updatedService.getPrice());

        return hospitalServiceRepository.save(service);
    }

    // ADMIN ACTIVATE OR DEACTIVATE HOSPITAL SERVICE
    @Transactional
    public String updateHospitalServiceStatus(
            Long hospitalId,
            Long serviceId,
            boolean active) {

        HospitalServiceEntity service =
                hospitalServiceRepository.findById(serviceId)
                        .orElseThrow(() ->
                                new RuntimeException("Hospital service not found."));

        if (!service.getHospital().getId().equals(hospitalId)) {
            throw new RuntimeException(
                    "This service does not belong to the specified hospital.");
        }

        service.setActive(active);
        hospitalServiceRepository.save(service);

        return active
                ? "Hospital service activated successfully."
                : "Hospital service deactivated successfully.";
    }
}
