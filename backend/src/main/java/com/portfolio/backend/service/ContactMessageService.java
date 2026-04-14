package com.portfolio.backend.service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import com.portfolio.backend.dto.ContactMessageRequest;
import com.portfolio.backend.dto.ContactMessageResponse;
import com.portfolio.backend.exception.ResourceNotFoundException;
import com.portfolio.backend.model.ContactMessage;
import com.portfolio.backend.repository.ContactMessageRepository;
import org.springframework.stereotype.Service;

@Service
public class ContactMessageService {

    private final ContactMessageRepository contactMessageRepository;

    public ContactMessageService(ContactMessageRepository contactMessageRepository) {
        this.contactMessageRepository = contactMessageRepository;
    }

    public ContactMessageResponse submitMessage(ContactMessageRequest request) {
        ContactMessage contactMessage = ContactMessage.builder()
            .name(request.name().trim())
            .email(request.email().trim())
            .message(request.message().trim())
            .submittedAt(Instant.now())
            .read(false)
            .build();

        return toResponse(contactMessageRepository.save(contactMessage));
    }

    public List<ContactMessageResponse> getAllMessages() {
        return contactMessageRepository.findAll()
            .stream()
            .sorted(Comparator.comparing(ContactMessage::getSubmittedAt).reversed())
            .map(this::toResponse)
            .toList();
    }

    public ContactMessageResponse getMessageById(String id) {
        return contactMessageRepository.findById(id)
            .map(this::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Contact message not found with id: " + id));
    }

    public ContactMessageResponse updateReadStatus(String id, boolean read) {
        ContactMessage existingMessage = contactMessageRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Contact message not found with id: " + id));

        existingMessage.setRead(read);

        return toResponse(contactMessageRepository.save(existingMessage));
    }

    public void deleteMessage(String id) {
        if (!contactMessageRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contact message not found with id: " + id);
        }

        contactMessageRepository.deleteById(id);
    }

    private ContactMessageResponse toResponse(ContactMessage contactMessage) {
        return new ContactMessageResponse(
            contactMessage.getId(),
            contactMessage.getName(),
            contactMessage.getEmail(),
            contactMessage.getMessage(),
            contactMessage.getSubmittedAt(),
            contactMessage.isRead()
        );
    }
}
