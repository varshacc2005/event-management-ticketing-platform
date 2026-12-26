package com.varsha.eventmanagementticketingplatform.event.service;

import com.varsha.eventmanagementticketingplatform.event.dto.EventRequest;
import com.varsha.eventmanagementticketingplatform.event.dto.EventResponse;
import com.varsha.eventmanagementticketingplatform.event.entity.Event;
import com.varsha.eventmanagementticketingplatform.event.entity.EventStatus;
import com.varsha.eventmanagementticketingplatform.event.repository.EventRepository;
import com.varsha.eventmanagementticketingplatform.user.entity.Role;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import com.varsha.eventmanagementticketingplatform.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EventService eventService;

    @Captor
    private ArgumentCaptor<Event> eventCaptor;

    private User organiser;
    private EventRequest validRequest;

    @BeforeEach
    void setUp() {
        organiser = new User();
        organiser.setId(1L);
        organiser.setName("Varsha");
        organiser.setEmail("organiser@example.com");
        organiser.setRole(Role.ORGANISER);

        validRequest = new EventRequest(
                "Spring Summit 2026",
                "Annual Java conference",
                "Bangalore",
                LocalDateTime.now().plusDays(10),
                LocalDateTime.now().plusDays(11)
        );
    }

    @Test
    @DisplayName("Organiser should create event with PENDING status")
    void createEvent_shouldSavePendingEvent() {
        when(userRepository.findByEmail("organiser@example.com")).thenReturn(Optional.of(organiser));
        when(eventRepository.save(any(Event.class))).thenAnswer(inv -> inv.getArgument(0));

        EventResponse response = eventService.createEvent(validRequest, "organiser@example.com");

        assertNotNull(response);
        verify(eventRepository, times(1)).save(eventCaptor.capture());
        Event saved = eventCaptor.getValue();
        assertEquals("Spring Summit 2026", saved.getTitle());
        assertEquals(EventStatus.PENDING, saved.getStatus());
        assertEquals(organiser, saved.getOrganiser());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ATTENDEE", "VOLUNTEER", "ADMIN"})
    @DisplayName("Non-organiser roles should be denied from creating events")
    void createEvent_shouldThrowAccessDeniedForNonOrganiser(String roleName) {
        User nonOrganiser = new User();
        nonOrganiser.setEmail("user@example.com");
        nonOrganiser.setRole(Role.valueOf(roleName));

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(nonOrganiser));

        assertThrows(AccessDeniedException.class,
                () -> eventService.createEvent(validRequest, "user@example.com"));
        verify(eventRepository, never()).save(any());
    }
}
