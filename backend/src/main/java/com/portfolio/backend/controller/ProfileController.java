package com.portfolio.backend.controller;

import java.net.URI;
import java.util.List;

import com.portfolio.backend.dto.ProfileRequest;
import com.portfolio.backend.dto.ProfileResponse;
import com.portfolio.backend.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/api/profiles")
    public List<ProfileResponse> getAllProfiles() {
        return profileService.getAllProfiles();
    }

    @GetMapping("/api/profiles/{id}")
    public ProfileResponse getProfileById(@PathVariable String id) {
        return profileService.getProfileById(id);
    }

    @PostMapping("/api/admin/profiles")
    public ResponseEntity<ProfileResponse> createProfile(@Valid @RequestBody ProfileRequest request) {
        ProfileResponse createdProfile = profileService.createProfile(request);
        return ResponseEntity
            .created(URI.create("/api/profiles/" + createdProfile.id()))
            .body(createdProfile);
    }

    @PutMapping("/api/admin/profiles/{id}")
    public ProfileResponse updateProfile(
        @PathVariable String id,
        @Valid @RequestBody ProfileRequest request
    ) {
        return profileService.updateProfile(id, request);
    }

    @DeleteMapping("/api/admin/profiles/{id}")
    public ResponseEntity<Void> deleteProfile(@PathVariable String id) {
        profileService.deleteProfile(id);
        return ResponseEntity.noContent().build();
    }
}
