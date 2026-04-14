package com.portfolio.backend.controller;

import java.net.URI;
import java.util.List;

import com.portfolio.backend.dto.ContactMessageRequest;
import com.portfolio.backend.dto.ContactMessageResponse;
import com.portfolio.backend.dto.ContactMessageStatusRequest;
import com.portfolio.backend.service.ContactMessageService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class ContactMessageController {

    private final ContactMessageService contactMessageService;

    public ContactMessageController(ContactMessageService contactMessageService) {
        this.contactMessageService = contactMessageService;
    }

    @PostMapping("/api/contact-messages")
    public ResponseEntity<ContactMessageResponse> submitMessage(
        @Valid @RequestBody ContactMessageRequest request
    ) {
        ContactMessageResponse createdMessage = contactMessageService.submitMessage(request);
        return ResponseEntity
            .created(URI.create("/api/admin/contact-messages/" + createdMessage.id()))
            .body(createdMessage);
    }

    @GetMapping("/api/admin/contact-messages")
    public List<ContactMessageResponse> getAllMessages() {
        return contactMessageService.getAllMessages();
    }

    @GetMapping("/api/admin/contact-messages/{id}")
    public ContactMessageResponse getMessageById(@PathVariable String id) {
        return contactMessageService.getMessageById(id);
    }

    @PatchMapping("/api/admin/contact-messages/{id}/read")
    public ContactMessageResponse updateReadStatus(
        @PathVariable String id,
        @RequestBody ContactMessageStatusRequest request
    ) {
        return contactMessageService.updateReadStatus(id, request.read());
    }

    @DeleteMapping("/api/admin/contact-messages/{id}")
    public ResponseEntity<Void> deleteMessage(@PathVariable String id) {
        contactMessageService.deleteMessage(id);
        return ResponseEntity.noContent().build();
    }
}
