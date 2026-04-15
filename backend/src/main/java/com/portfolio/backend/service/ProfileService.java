package com.portfolio.backend.service;

import java.util.List;

import com.portfolio.backend.dto.ProfileRequest;
import com.portfolio.backend.dto.ProfileResponse;
import com.portfolio.backend.exception.ResourceNotFoundException;
import com.portfolio.backend.model.Profile;
import com.portfolio.backend.repository.ProfileRepository;
import org.springframework.stereotype.Service;

@Service
public class ProfileService {

    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public List<ProfileResponse> getAllProfiles() {
        return profileRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public ProfileResponse getProfileById(String id) {
        return profileRepository.findById(id)
            .map(this::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Profile not found with id: " + id));
    }

    public ProfileResponse createProfile(ProfileRequest request) {
        Profile profile = Profile.builder()
            .fullName(request.fullName().trim())
            .headline(request.headline().trim())
            .bio(request.bio().trim())
            .email(request.email().trim())
            .phoneNumber(normalizeOptionalValue(request.phoneNumber()))
            .location(request.location().trim())
            .githubUrl(normalizeOptionalValue(request.githubUrl()))
            .linkedInUrl(normalizeOptionalValue(request.linkedInUrl()))
            .build();

        return toResponse(profileRepository.save(profile));
    }

    public ProfileResponse updateProfile(String id, ProfileRequest request) {
        Profile existingProfile = profileRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Profile not found with id: " + id));

        existingProfile.setFullName(request.fullName().trim());
        existingProfile.setHeadline(request.headline().trim());
        existingProfile.setBio(request.bio().trim());
        existingProfile.setEmail(request.email().trim());
        existingProfile.setPhoneNumber(normalizeOptionalValue(request.phoneNumber()));
        existingProfile.setLocation(request.location().trim());
        existingProfile.setGithubUrl(normalizeOptionalValue(request.githubUrl()));
        existingProfile.setLinkedInUrl(normalizeOptionalValue(request.linkedInUrl()));

        return toResponse(profileRepository.save(existingProfile));
    }

    public void deleteProfile(String id) {
        if (!profileRepository.existsById(id)) {
            throw new ResourceNotFoundException("Profile not found with id: " + id);
        }

        profileRepository.deleteById(id);
    }

    private ProfileResponse toResponse(Profile profile) {
        return new ProfileResponse(
            profile.getId(),
            profile.getFullName(),
            profile.getHeadline(),
            profile.getBio(),
            profile.getEmail(),
            profile.getPhoneNumber(),
            profile.getLocation(),
            profile.getGithubUrl(),
            profile.getLinkedInUrl()
        );
    }

    private String normalizeOptionalValue(String value) {
        if (value == null) {
            return null;
        }

        String trimmedValue = value.trim();
        return trimmedValue.isEmpty() ? null : trimmedValue;
    }
}
