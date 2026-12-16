
package com.healthcare.doctorappointment.config;

import com.healthcare.doctorappointment.repository.AdminRepository;
import com.healthcare.doctorappointment.service.AdminService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminAccountInitializer implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final AdminService adminService;

    @Value("${app.admin.name:Healthcare Administrator}")
    private String adminName;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    public AdminAccountInitializer(
            AdminRepository adminRepository,
            AdminService adminService) {

        this.adminRepository = adminRepository;
        this.adminService = adminService;
    }

    @Override
    public void run(String... args) {

        if (adminEmail.isBlank() || adminPassword.isBlank()) {
            System.out.println("Admin credentials are not configured.");
            return;
        }

        if (!adminRepository.existsByEmail(adminEmail)) {

            adminService.registerAdmin(
                    adminName,
                    adminEmail,
                    adminPassword
            );

            System.out.println("Initial admin account created!");

        } else {

            System.out.println("Admin account already exists.");
        }
    }
}
