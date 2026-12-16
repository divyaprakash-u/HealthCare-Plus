
package com.healthcare.doctorappointment.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .securityContext(context -> context
                .securityContextRepository(
                    securityContextRepository()
                )
            )

            .sessionManagement(session -> session
                .sessionCreationPolicy(
                    SessionCreationPolicy.IF_REQUIRED
                )
            )

            // Authentication and authorization error handling
            .exceptionHandling(exception -> exception

                // Unauthenticated users
                .authenticationEntryPoint((request, response, authException) -> {

                    String uri = request.getRequestURI();

                    // API requests return 401
                    if (uri.startsWith("/api/")) {
                        response.sendError(401, "Please login first.");
                        return;
                    }

                    // Redirect according to requested page
                    if (uri.startsWith("/patient/")) {
                        response.sendRedirect("/patient/login.html");
                    }
                    else if (uri.startsWith("/doctor/")) {
                        response.sendRedirect("/doctor/login.html");
                    }
                    else if (uri.startsWith("/admin/")) {
                        response.sendRedirect("/admin/login.html");
                    }
                    else {
                        response.sendRedirect("/login-portal.html");
                    }
                })

                // Authenticated users with the wrong role
                .accessDeniedHandler((request, response, accessDeniedException) -> {

                    String uri = request.getRequestURI();

                    // API authorization errors return 403
                    if (uri.startsWith("/api/")) {
                        response.sendError(403, "Access denied.");
                        return;
                    }

                    var authentication =
                            SecurityContextHolder.getContext().getAuthentication();

                    if (authentication != null) {

                        var authorities = authentication.getAuthorities();

                        if (authorities.stream().anyMatch(
                                a -> a.getAuthority().equals("ROLE_PATIENT"))) {

                            response.sendRedirect("/patient/dashboard.html");
                        }
                        else if (authorities.stream().anyMatch(
                                a -> a.getAuthority().equals("ROLE_DOCTOR"))) {

                            response.sendRedirect("/doctor/dashboard.html");
                        }
                        else if (authorities.stream().anyMatch(
                                a -> a.getAuthority().equals("ROLE_ADMIN"))) {

                            response.sendRedirect("/admin/dashboard.html");
                        }
                        else {
                            response.sendError(403, "Access denied.");
                        }

                    } else {
                        response.sendError(403, "Access denied.");
                    }
                })
            )

            // URL authorization rules
            .authorizeHttpRequests(auth -> auth

                // Public login and registration APIs
                .requestMatchers(
                    "/api/patients/register",
                    "/api/patients/login",
                    "/api/doctors/register",
                    "/api/doctors/login",
                    "/api/admin/login"
                ).permitAll()

                // Authenticated users
                .requestMatchers(
                    "/api/auth/me",
                    "/api/auth/logout"
                ).authenticated()

                // Public doctor directory
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/doctors"
                ).permitAll()

                // Doctor's own availability
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/doctor-availability/my-availability"
                ).hasRole("DOCTOR")

                // Public availability viewing
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/doctor-availability/{doctorId}"
                ).permitAll()

                // Doctor prescription APIs
                .requestMatchers(
                    "/api/prescriptions/doctor/**"
                ).hasRole("DOCTOR")

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/prescriptions"
                ).hasRole("DOCTOR")

                // Patient prescription APIs
                .requestMatchers(
                    "/api/prescriptions/patient/**"
                ).hasRole("PATIENT")

                // Doctor availability management
                .requestMatchers(
                    "/api/doctor-availability/**"
                ).hasRole("DOCTOR")

                // Doctor appointment listing
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/appointments/doctor/**"
                ).hasRole("DOCTOR")

                // Doctor appointment approval/rejection
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/appointments/doctor/**"
                ).hasRole("DOCTOR")

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/appointments/doctor/**"
                ).hasRole("DOCTOR")

                // Patient-only medicine reminder APIs
                .requestMatchers(
                    "/api/medicine-reminders/**"
                ).hasRole("PATIENT")

                // Patient-only APIs
                .requestMatchers(
                    "/api/patients/**"
                ).hasRole("PATIENT")

                // Patient-only medical record APIs
                .requestMatchers(
                    "/api/medical-records/**"
                ).hasRole("PATIENT")

                .requestMatchers(
                    "/api/emergency-medical-summary/**"
                ).hasRole("PATIENT")

                // Patient appointment APIs
                .requestMatchers(
                    "/api/appointments/**"
                ).hasRole("PATIENT")

                // Doctor-only APIs
                .requestMatchers(
                    "/api/doctors/**"
                ).hasRole("DOCTOR")

                // Admin-only healthcare scheme management
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/healthcare-schemes"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/healthcare-schemes/**"
                ).hasRole("ADMIN")

                // Public healthcare scheme viewing
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/healthcare-schemes/**"
                ).permitAll()

                // Admin-only hospital management
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/hospitals"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/hospitals/*/services"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/hospitals/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/hospitals/*/services/**"
                ).hasRole("ADMIN")

                // Public hospital viewing
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/hospitals/**"
                ).permitAll()

                // Patient donation APIs
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/donations"
                ).hasRole("PATIENT")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/donations/my-campaigns"
                ).hasRole("PATIENT")

                // Admin donation APIs
                .requestMatchers(
                    "/api/donations/admin/**"
                ).hasRole("ADMIN")

                // Admin-only APIs
                .requestMatchers(
                    "/api/admin/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    "/public/medical-profile.html",
                    "/public/medical-profile/**",
                    "/api/public/medical-profile/**"
                ).permitAll()

                // Public frontend pages and static resources
                .requestMatchers(
                    "/",
                    "/index.html",
                    "/login-portal.html",
                    "/donation-help.html",
                    "/donation-form.html",



                    // Patient public pages
                    "/patient/login.html",
                    "/patient/register.html",

                    // Doctor login
                    "/doctor/login.html",

                    // Admin login
                    "/admin/login.html",

                    // Static resources
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/assets/**",
                    "/favicon.ico"
                ).permitAll()

                // Patient pages require PATIENT role
                .requestMatchers(
                    "/patient/**"
                ).hasRole("PATIENT")

                // Doctor pages require DOCTOR role
                .requestMatchers(
                    "/doctor/**"
                ).hasRole("DOCTOR")

                // Admin pages require ADMIN role
                .requestMatchers(
                    "/admin/**"
                ).hasRole("ADMIN")

                // All remaining requests require authentication
                .anyRequest().authenticated()
            )

            // Disable default login mechanisms
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable());

        return http.build();
    }
}
