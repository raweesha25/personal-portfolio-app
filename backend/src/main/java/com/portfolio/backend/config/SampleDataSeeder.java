package com.portfolio.backend.config;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.portfolio.backend.model.Certificate;
import com.portfolio.backend.model.ContactMessage;
import com.portfolio.backend.model.Profile;
import com.portfolio.backend.model.Project;
import com.portfolio.backend.model.Skill;
import com.portfolio.backend.repository.CertificateRepository;
import com.portfolio.backend.repository.ContactMessageRepository;
import com.portfolio.backend.repository.ProfileRepository;
import com.portfolio.backend.repository.ProjectRepository;
import com.portfolio.backend.repository.SkillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SampleDataSeeder {

    @Bean
    @ConditionalOnProperty(name = "app.seed-data.enabled", havingValue = "true")
    CommandLineRunner seedSampleData(
        ProfileRepository profileRepository,
        ProjectRepository projectRepository,
        SkillRepository skillRepository,
        CertificateRepository certificateRepository,
        ContactMessageRepository contactMessageRepository
    ) {
        return args -> {
            Profile defaultProfile = Profile.builder()
                .fullName("Raweesha Madushani")
                .headline("Data Science Undergraduate | Aspiring Data Analyst")
                .bio("Enthusiastic and detail-oriented Data Science undergraduate at SLIIT with hands-on experience in data analysis, machine learning, SQL, data visualization, and predictive modeling.")
                .email("raweeshamadushani76@gmail.com")
                .location("Kaduwela, Sri Lanka")
                .build();

            if (profileRepository.count() == 0) {
                profileRepository.save(defaultProfile);
            } else {
                profileRepository.findAll().stream()
                    .filter(profile -> !defaultProfile.getFullName().equals(profile.getFullName())
                        || !defaultProfile.getEmail().equals(profile.getEmail()))
                    .findFirst()
                    .ifPresent(profile -> {
                        profile.setFullName(defaultProfile.getFullName());
                        profile.setHeadline(defaultProfile.getHeadline());
                        profile.setBio(defaultProfile.getBio());
                        profile.setEmail(defaultProfile.getEmail());
                        profile.setLocation(defaultProfile.getLocation());
                        profileRepository.save(profile);
                    });
            }

            if (projectRepository.count() == 0) {
                projectRepository.saveAll(List.of(
                    Project.builder()
                        .title("Smart Campus Management System")
                        .description("A full-stack university project focused on managing campus services, student workflows, and admin operations with a modern web interface.")
                        .technologies(List.of("React", "Spring Boot", "MongoDB"))
                        .githubUrl("https://github.com/example/smart-campus")
                        .liveDemoUrl("https://smart-campus-demo.example.com")
                        .featured(true)
                        .build(),
                    Project.builder()
                        .title("Personal Portfolio Platform")
                        .description("A portfolio application with public content pages, secure admin routes, and backend-driven CRUD modules for projects, skills, certificates, and contact messages.")
                        .technologies(List.of("React", "Tailwind CSS", "Spring Security"))
                        .githubUrl("https://github.com/example/portfolio-app")
                        .liveDemoUrl(null)
                        .featured(true)
                        .build(),
                    Project.builder()
                        .title("Task Tracker API")
                        .description("A backend-first practice project for learning REST API design, validation, and repository-based service layers.")
                        .technologies(List.of("Java", "Spring Boot", "REST API"))
                        .githubUrl("https://github.com/example/task-tracker-api")
                        .liveDemoUrl(null)
                        .featured(false)
                        .build()
                ));
            }

            if (skillRepository.count() == 0) {
                skillRepository.saveAll(List.of(
                    Skill.builder().name("React").category("Frontend").level("Advanced").build(),
                    Skill.builder().name("Tailwind CSS").category("Frontend").level("Intermediate").build(),
                    Skill.builder().name("Spring Boot").category("Backend").level("Advanced").build(),
                    Skill.builder().name("MongoDB").category("Database").level("Intermediate").build(),
                    Skill.builder().name("GitHub Actions").category("DevOps").level("Beginner").build(),
                    Skill.builder().name("REST API Design").category("Backend").level("Intermediate").build()
                ));
            }

            if (certificateRepository.count() == 0) {
                certificateRepository.saveAll(List.of(
                    Certificate.builder()
                        .title("AWS Cloud Practitioner")
                        .issuer("Amazon Web Services")
                        .issueDate(LocalDate.of(2025, 9, 10))
                        .credentialUrl("https://example.com/certificates/aws-cloud-practitioner")
                        .build(),
                    Certificate.builder()
                        .title("Meta Front-End Developer")
                        .issuer("Meta")
                        .issueDate(LocalDate.of(2026, 1, 20))
                        .credentialUrl("https://example.com/certificates/meta-frontend")
                        .build(),
                    Certificate.builder()
                        .title("Google UX Design")
                        .issuer("Google")
                        .issueDate(LocalDate.of(2024, 6, 1))
                        .credentialUrl(null)
                        .build()
                ));
            }

            if (contactMessageRepository.count() == 0) {
                contactMessageRepository.saveAll(List.of(
                    ContactMessage.builder()
                        .name("Jane Smith")
                        .email("jane.smith@example.com")
                        .message("I liked your portfolio project and would love to discuss a frontend collaboration.")
                        .submittedAt(Instant.parse("2026-04-12T08:30:00Z"))
                        .read(false)
                        .build(),
                    ContactMessage.builder()
                        .name("Michael Lee")
                        .email("michael.lee@example.com")
                        .message("Your Spring Boot work looks great. Are you available for freelance backend support?")
                        .submittedAt(Instant.parse("2026-04-13T10:15:00Z"))
                        .read(true)
                        .build()
                ));
            }
        };
    }
}
