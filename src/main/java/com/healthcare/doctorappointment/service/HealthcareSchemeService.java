
package com.healthcare.doctorappointment.service;

import com.healthcare.doctorappointment.entity.HealthcareScheme;
import com.healthcare.doctorappointment.repository.HealthcareSchemeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HealthcareSchemeService {

    private final HealthcareSchemeRepository schemeRepository;

    public HealthcareSchemeService(
            HealthcareSchemeRepository schemeRepository) {

        this.schemeRepository = schemeRepository;
    }

    // GET ALL ACTIVE HEALTHCARE SCHEMES
    @Transactional(readOnly = true)
    public List<HealthcareScheme> getAllActiveSchemes() {

        return schemeRepository.findByActiveTrue();
    }

    // GET ACTIVE SCHEMES FOR A PARTICULAR STATE
    @Transactional(readOnly = true)
    public List<HealthcareScheme> getSchemesByState(String state) {

        if (state == null || state.isBlank()) {
            return getAllActiveSchemes();
        }

        return schemeRepository.findByActiveTrueAndStateIn(
                List.of("ALL", state.trim())
        );
    }

    // ADD NEW HEALTHCARE SCHEME
    @Transactional
    public HealthcareScheme addScheme(HealthcareScheme scheme) {

        scheme.setId(null);
        scheme.setActive(true);

        return schemeRepository.save(scheme);
    }

    // UPDATE EXISTING HEALTHCARE SCHEME
    @Transactional
    public HealthcareScheme updateScheme(
            Long schemeId,
            HealthcareScheme updatedScheme) {

        HealthcareScheme scheme = schemeRepository.findById(schemeId)
                .orElseThrow(() ->
                        new RuntimeException("Healthcare scheme not found.")
                );

        scheme.setSchemeName(updatedScheme.getSchemeName());
        scheme.setDescription(updatedScheme.getDescription());
        scheme.setEligibility(updatedScheme.getEligibility());
        scheme.setBenefits(updatedScheme.getBenefits());
        scheme.setRequiredDocuments(updatedScheme.getRequiredDocuments());
        scheme.setApplicationProcess(updatedScheme.getApplicationProcess());
        scheme.setOfficialWebsite(updatedScheme.getOfficialWebsite());
        scheme.setState(updatedScheme.getState());

        return schemeRepository.save(scheme);
    }

    // ACTIVATE OR DEACTIVATE SCHEME
    @Transactional
    public String updateSchemeStatus(Long schemeId, boolean active) {

        HealthcareScheme scheme = schemeRepository.findById(schemeId)
                .orElseThrow(() ->
                        new RuntimeException("Healthcare scheme not found.")
                );

        scheme.setActive(active);

        schemeRepository.save(scheme);

        return active
                ? "Healthcare scheme activated successfully."
                : "Healthcare scheme deactivated successfully.";
    }
}
