package com.portfolio.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import com.portfolio.backend.dto.ContactMessageRequest;
import com.portfolio.backend.dto.ContactMessageResponse;
import com.portfolio.backend.exception.ResourceNotFoundException;
import com.portfolio.backend.model.ContactMessage;
import com.portfolio.backend.repository.ContactMessageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContactMessageServiceTest {

    @Mock
    private ContactMessageRepository contactMessageRepository;

    @InjectMocks
    private ContactMessageService contactMessageService;

    @Test
    void shouldSubmitMessageWithTrimmedValues() {
        ContactMessageRequest request = new ContactMessageRequest(
            " Raweesha ",
            " raweesha@example.com ",
            " I would like to discuss a project. "
        );

        ContactMessage savedMessage = ContactMessage.builder()
            .id("message-1")
            .name("Raweesha")
            .email("raweesha@example.com")
            .message("I would like to discuss a project.")
            .submittedAt(Instant.parse("2026-04-14T05:00:00Z"))
            .read(false)
            .build();

        when(contactMessageRepository.save(any(ContactMessage.class))).thenReturn(savedMessage);

        ContactMessageResponse response = contactMessageService.submitMessage(request);

        assertThat(response.id()).isEqualTo("message-1");
        assertThat(response.name()).isEqualTo("Raweesha");
        assertThat(response.email()).isEqualTo("raweesha@example.com");
        assertThat(response.read()).isFalse();
    }

    @Test
    void shouldReturnMessageById() {
        ContactMessage contactMessage = ContactMessage.builder()
            .id("message-2")
            .name("Jane")
            .email("jane@example.com")
            .message("Let's connect.")
            .submittedAt(Instant.parse("2026-04-14T06:00:00Z"))
            .read(true)
            .build();

        when(contactMessageRepository.findById("message-2")).thenReturn(Optional.of(contactMessage));

        ContactMessageResponse response = contactMessageService.getMessageById("message-2");

        assertThat(response.name()).isEqualTo("Jane");
        assertThat(response.read()).isTrue();
    }

    @Test
    void shouldUpdateReadStatus() {
        ContactMessage existingMessage = ContactMessage.builder()
            .id("message-3")
            .name("Alex")
            .email("alex@example.com")
            .message("Hello")
            .submittedAt(Instant.parse("2026-04-14T07:00:00Z"))
            .read(false)
            .build();

        ContactMessage updatedMessage = ContactMessage.builder()
            .id("message-3")
            .name("Alex")
            .email("alex@example.com")
            .message("Hello")
            .submittedAt(Instant.parse("2026-04-14T07:00:00Z"))
            .read(true)
            .build();

        when(contactMessageRepository.findById("message-3")).thenReturn(Optional.of(existingMessage));
        when(contactMessageRepository.save(any(ContactMessage.class))).thenReturn(updatedMessage);

        ContactMessageResponse response = contactMessageService.updateReadStatus("message-3", true);

        assertThat(response.read()).isTrue();
    }

    @Test
    void shouldThrowWhenMessageDoesNotExist() {
        when(contactMessageRepository.findById("missing-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> contactMessageService.getMessageById("missing-id"))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Contact message not found with id: missing-id");
    }

    @Test
    void shouldDeleteExistingMessage() {
        when(contactMessageRepository.existsById("message-4")).thenReturn(true);

        contactMessageService.deleteMessage("message-4");

        verify(contactMessageRepository).deleteById("message-4");
    }

    @Test
    void shouldNotDeleteMissingMessage() {
        when(contactMessageRepository.existsById("missing-id")).thenReturn(false);

        assertThatThrownBy(() -> contactMessageService.deleteMessage("missing-id"))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Contact message not found with id: missing-id");

        verify(contactMessageRepository, never()).deleteById(any());
    }
}
