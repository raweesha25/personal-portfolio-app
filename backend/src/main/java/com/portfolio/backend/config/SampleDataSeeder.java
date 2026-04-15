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
                .bio("Enthusiastic and detail-oriented Data Science undergraduate at SLIIT, specializing in Data Science. Skilled in data analysis, machine learning, SQL, and data visualization, with hands-on experience working with structured and unstructured data.")
                .email("raweeshamadushani76@gmail.com")
                .phoneNumber("+94 71 777 6610")
                .location("Kaduwela, Sri Lanka")
                .githubUrl("https://github.com/raweesha25")
                .linkedInUrl("https://linkedin.com/in/raweesha-madushani")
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
                        profile.setPhoneNumber(defaultProfile.getPhoneNumber());
                        profile.setLocation(defaultProfile.getLocation());
                        profile.setGithubUrl(defaultProfile.getGithubUrl());
                        profile.setLinkedInUrl(defaultProfile.getLinkedInUrl());
                        profileRepository.save(profile);
                    });
            }

            projectRepository.deleteAll();
            projectRepository.saveAll(List.of(
                Project.builder()
                    .title("Insurance Claim Management System (Lumiere)")
                    .description("Developed a full-stack insurance claim platform using the MERN stack with secure JWT-based authentication, role-based access, real-time notifications, document handling, and AI-assisted document processing.")
                    .technologies(List.of("Node.js", "React.js", "Express.js", "MongoDB Atlas", "Tailwind CSS", "JWT", "Socket.IO", "Azure Blob Storage"))
                    .githubUrl(null)
                    .liveDemoUrl(null)
                    .featured(true)
                    .build(),
                Project.builder()
                    .title("Chocolate Data Warehouse and BI Solution")
                    .description("Designed and implemented an end-to-end data warehousing solution with ETL pipelines, a star schema warehouse, slowly changing dimensions, SSAS OLAP cube development, and Power BI dashboards for business insights.")
                    .technologies(List.of("SQL Server", "T-SQL", "SSIS", "SSAS", "Power BI", "Data Warehousing"))
                    .githubUrl(null)
                    .liveDemoUrl(null)
                    .featured(true)
                    .build(),
                Project.builder()
                    .title("Customer Churn Prediction Model")
                    .description("Built a machine learning workflow for customer churn prediction including data cleaning, EDA, feature preparation, model training with Logistic Regression and Random Forest, and performance evaluation using classification metrics.")
                    .technologies(List.of("Python", "Pandas", "NumPy", "Scikit-learn", "Seaborn", "Jupyter Notebook"))
                    .githubUrl(null)
                    .liveDemoUrl(null)
                    .featured(true)
                    .build(),
                Project.builder()
                    .title("Customer Satisfaction Analysis Using R")
                    .description("Cleaned and analyzed a large customer dataset in R, applied logistic regression, built a satisfaction prediction model, and visualized findings to understand service quality and customer satisfaction.")
                    .technologies(List.of("R", "RStudio", "Logistic Regression", "ggplot2", "Data Visualization"))
                    .githubUrl(null)
                    .liveDemoUrl(null)
                    .featured(false)
                    .build()
            ));

            skillRepository.deleteAll();
            skillRepository.saveAll(List.of(
                Skill.builder().name("Python").category("Programming").level("Advanced").build(),
                Skill.builder().name("SQL").category("Programming").level("Advanced").build(),
                Skill.builder().name("R").category("Programming").level("Intermediate").build(),
                Skill.builder().name("Data Cleaning").category("Data Science").level("Advanced").build(),
                Skill.builder().name("Exploratory Data Analysis").category("Data Science").level("Advanced").build(),
                Skill.builder().name("Machine Learning").category("Data Science").level("Intermediate").build(),
                Skill.builder().name("Predictive Modeling").category("Data Science").level("Intermediate").build(),
                Skill.builder().name("Pandas").category("Libraries and Frameworks").level("Advanced").build(),
                Skill.builder().name("NumPy").category("Libraries and Frameworks").level("Intermediate").build(),
                Skill.builder().name("Scikit-learn").category("Libraries and Frameworks").level("Intermediate").build(),
                Skill.builder().name("Power BI").category("Visualization and BI").level("Advanced").build(),
                Skill.builder().name("Matplotlib").category("Visualization and BI").level("Intermediate").build(),
                Skill.builder().name("MySQL").category("Databases").level("Intermediate").build(),
                Skill.builder().name("Microsoft SQL Server").category("Databases").level("Intermediate").build(),
                Skill.builder().name("MongoDB").category("Databases").level("Intermediate").build(),
                Skill.builder().name("Git and GitHub").category("Tools and Platforms").level("Intermediate").build()
            ));

            certificateRepository.deleteAll();
            certificateRepository.saveAll(List.of(
                Certificate.builder()
                    .title("Dean's List - Year 1 Semester 1")
                    .issuer("SLIIT")
                    .issueDate(LocalDate.of(2024, 3, 1))
                    .credentialUrl(null)
                    .build(),
                Certificate.builder()
                    .title("BSc (Hons) in Information Technology - Data Science")
                    .issuer("Sri Lanka Institute of Information Technology")
                    .issueDate(LocalDate.of(2027, 12, 1))
                    .credentialUrl(null)
                    .build(),
                Certificate.builder()
                    .title("G.C.E. Ordinary Level - 8 A's and 1 B")
                    .issuer("Saranath College Kuliyapitiya")
                    .issueDate(LocalDate.of(2017, 12, 1))
                    .credentialUrl(null)
                    .build()
            ));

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
