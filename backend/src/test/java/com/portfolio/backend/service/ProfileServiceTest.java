package com.portfolio.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.portfolio.backend.dto.ProfileRequest;
import com.portfolio.backend.dto.ProfileResponse;
import com.portfolio.backend.exception.ResourceNotFoundException;
import com.portfolio.backend.model.Profile;
import com.portfolio.backend.repository.ProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private ProfileRepository profileRepository;

    @InjectMocks
    private ProfileService profileService;

    @Test
    void shouldCreateProfileWithTrimmedValues() {
        ProfileRequest request = new ProfileRequest(
            " Raweesha Madushani ",
            " Full-Stack Developer ",
            " I build portfolio and business web applications. ",
            " raweesha@example.com ",
            " +94 71 777 6610 ",
            " Colombo, Sri Lanka ",
            " https://github.com/raweesha25 ",
            " https://linkedin.com/in/raweesha-madushani "
        );

        Profile savedProfile = Profile.builder()
            .id("profile-1")
            .fullName("Raweesha Madushani")
            .headline("Full-Stack Developer")
            .bio("I build portfolio and business web applications.")
            .email("raweesha@example.com")
            .phoneNumber("+94 71 777 6610")
            .location("Colombo, Sri Lanka")
            .githubUrl("https://github.com/raweesha25")
            .linkedInUrl("https://linkedin.com/in/raweesha-madushani")
            .build();

        when(profileRepository.save(any(Profile.class))).thenReturn(savedProfile);

        ProfileResponse response = profileService.createProfile(request);

        assertThat(response.id()).isEqualTo("profile-1");
        assertThat(response.fullName()).isEqualTo("Raweesha Madushani");
        assertThat(response.email()).isEqualTo("raweesha@example.com");
        assertThat(response.phoneNumber()).isEqualTo("+94 71 777 6610");
        assertThat(response.location()).isEqualTo("Colombo, Sri Lanka");
        assertThat(response.githubUrl()).isEqualTo("https://github.com/raweesha25");
        assertThat(response.linkedInUrl()).isEqualTo("https://linkedin.com/in/raweesha-madushani");
    }

    @Test
    void shouldReturnProfileById() {
        Profile profile = Profile.builder()
            .id("profile-2")
            .fullName("Raweesha Madushani")
            .headline("Backend Developer")
            .bio("Focused on Spring Boot and MongoDB")
            .email("raweesha@example.com")
            .phoneNumber("+94 71 777 6610")
            .location("Sri Lanka")
            .githubUrl("https://github.com/raweesha25")
            .linkedInUrl("https://linkedin.com/in/raweesha-madushani")
            .build();

        when(profileRepository.findById("profile-2")).thenReturn(Optional.of(profile));

        ProfileResponse response = profileService.getProfileById("profile-2");

        assertThat(response.headline()).isEqualTo("Backend Developer");
        assertThat(response.phoneNumber()).isEqualTo("+94 71 777 6610");
        assertThat(response.location()).isEqualTo("Sri Lanka");
        assertThat(response.githubUrl()).isEqualTo("https://github.com/raweesha25");
    }

    @Test
    void shouldThrowWhenProfileDoesNotExist() {
        when(profileRepository.findById("missing-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> profileService.getProfileById("missing-id"))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Profile not found with id: missing-id");
    }

    @Test
    void shouldDeleteExistingProfile() {
        when(profileRepository.existsById("profile-3")).thenReturn(true);

        profileService.deleteProfile("profile-3");

        verify(profileRepository).deleteById("profile-3");
    }

    @Test
    void shouldNotDeleteMissingProfile() {
        when(profileRepository.existsById("missing-id")).thenReturn(false);

        assertThatThrownBy(() -> profileService.deleteProfile("missing-id"))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Profile not found with id: missing-id");

        verify(profileRepository, never()).deleteById(any());
    }
}
