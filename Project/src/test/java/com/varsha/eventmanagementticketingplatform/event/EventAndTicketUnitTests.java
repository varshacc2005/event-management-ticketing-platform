package com.varsha.eventmanagementticketingplatform.event;

import com.varsha.eventmanagementticketingplatform.event.dto.EventResponse;
import com.varsha.eventmanagementticketingplatform.event.entity.Event;
import com.varsha.eventmanagementticketingplatform.event.entity.EventStatus;
import com.varsha.eventmanagementticketingplatform.event.repository.EventRepository;
import com.varsha.eventmanagementticketingplatform.event.service.EventService;
import com.varsha.eventmanagementticketingplatform.ticket.dto.TicketCategoryRequest;
import com.varsha.eventmanagementticketingplatform.ticket.dto.TicketCategoryResponse;
import com.varsha.eventmanagementticketingplatform.ticket.entity.TicketCategory;
import com.varsha.eventmanagementticketingplatform.ticket.repository.TicketCategoryRepository;
import com.varsha.eventmanagementticketingplatform.ticket.service.TicketCategoryService;
import com.varsha.eventmanagementticketingplatform.user.entity.Role;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import com.varsha.eventmanagementticketingplatform.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventAndTicketUnitTests {

    @Mock private EventRepository eventRepository;
    @Mock private UserRepository userRepository;
    @Mock private TicketCategoryRepository categoryRepository;

    @Test
    void approveAndPublishEventFollowsStatusTransitionsAndOwnership() {
        EventService eventService = new EventService(eventRepository, userRepository);

        User admin = makeUser(1L, "admin@test.com", Role.ADMIN);
        User organiser = makeUser(2L, "org@test.com", Role.ORGANISER);
        User otherOrg = makeUser(3L, "other@test.com", Role.ORGANISER);

        Event event = makeEvent(10L, organiser, EventStatus.PENDING);

        when(userRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(admin));
        when(userRepository.findByEmail("org@test.com")).thenReturn(Optional.of(organiser));
        when(userRepository.findByEmail("other@test.com")).thenReturn(Optional.of(otherOrg));
        when(eventRepository.findById(10L)).thenReturn(Optional.of(event));
        when(eventRepository.save(any(Event.class))).thenAnswer(inv -> inv.getArgument(0));

        // Non-admin cannot approve
        assertThrows(AccessDeniedException.class,
                () -> eventService.approveEvent(10L, "org@test.com"));

        // Admin approves PENDING -> APPROVED
        EventResponse approved = eventService.approveEvent(10L, "admin@test.com");
        assertEquals("APPROVED", approved.status());

        // Other organiser cannot publish
        assertThrows(AccessDeniedException.class,
                () -> eventService.publishEvent(10L, "other@test.com"));

        // Owner organiser publishes APPROVED -> PUBLISHED
        EventResponse published = eventService.publishEvent(10L, "org@test.com");
        assertEquals("PUBLISHED", published.status());
    }

    @Test
    void ticketCategoryUpdateValidatesSoldQuantityAndEventMatch() {
        TicketCategoryService categoryService = new TicketCategoryService(
                categoryRepository, eventRepository, userRepository);

        User organiser = makeUser(2L, "org@test.com", Role.ORGANISER);
        Event event = makeEvent(10L, organiser, EventStatus.APPROVED);
        Event otherEvent = makeEvent(99L, organiser, EventStatus.APPROVED);

        TicketCategory category = new TicketCategory();
        category.setEvent(event);
        category.setName("VIP");
        category.setPrice(new BigDecimal("150.00"));
        category.setTotalQuantity(50);
        category.setAvailableQuantity(40); // 10 already sold

        when(userRepository.findByEmail("org@test.com")).thenReturn(Optional.of(organiser));
        when(eventRepository.findById(10L)).thenReturn(Optional.of(event));
        when(eventRepository.findById(99L)).thenReturn(Optional.of(otherEvent));
        when(categoryRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(any(TicketCategory.class))).thenAnswer(inv -> inv.getArgument(0));

        // Cannot update category under unrelated event
        TicketCategoryRequest validReq = new TicketCategoryRequest(
                "VIP", "Front row", new BigDecimal("175.00"), 60);
        assertThrows(IllegalArgumentException.class,
                () -> categoryService.updateCategory(99L, 5L, validReq, "org@test.com"));

        // Cannot reduce totalQuantity below sold (10)
        TicketCategoryRequest tooSmallReq = new TicketCategoryRequest(
                "VIP", "Front row", new BigDecimal("175.00"), 5);
        assertThrows(IllegalArgumentException.class,
                () -> categoryService.updateCategory(10L, 5L, tooSmallReq, "org@test.com"));

        // Valid update adjusts availableQuantity = 60 - 10 = 50
        TicketCategoryResponse updated = categoryService.updateCategory(10L, 5L, validReq, "org@test.com");
        assertEquals(60, updated.totalQuantity());
        assertEquals(50, updated.availableQuantity());
        assertEquals(new BigDecimal("175.00"), updated.price());
    }

    private User makeUser(Long id, String email, Role role) {
        User u = new User();
        u.setId(id);
        u.setName(email);
        u.setEmail(email);
        u.setRole(role);
        return u;
    }

    private Event makeEvent(Long id, User organiser, EventStatus status) {
        Event e = new Event();
        e.setId(id);
        e.setOrganiser(organiser);
        e.setTitle("Tech Conf");
        e.setVenue("Main Hall");
        e.setStartDate(LocalDateTime.now().plusDays(10));
        e.setEndDate(LocalDateTime.now().plusDays(11));
        e.setStatus(status);
        return e;
    }
}
