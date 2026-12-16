package com.varsha.eventmanagementticketingplatform.ticket.service;

import com.varsha.eventmanagementticketingplatform.event.entity.Event;
import com.varsha.eventmanagementticketingplatform.event.entity.EventStatus;
import com.varsha.eventmanagementticketingplatform.event.repository.EventRepository;
import com.varsha.eventmanagementticketingplatform.ticket.dto.TicketCategoryRequest;
import com.varsha.eventmanagementticketingplatform.ticket.dto.TicketCategoryResponse;
import com.varsha.eventmanagementticketingplatform.ticket.entity.TicketCategory;
import com.varsha.eventmanagementticketingplatform.ticket.repository.TicketCategoryRepository;
import com.varsha.eventmanagementticketingplatform.user.entity.Role;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import com.varsha.eventmanagementticketingplatform.user.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TicketCategoryService {

    private final TicketCategoryRepository categoryRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public TicketCategoryService(
            TicketCategoryRepository categoryRepository,
            EventRepository eventRepository,
            UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TicketCategory createCategory(
            Long eventId,
            String name,
            String description,
            BigDecimal price,
            Integer quantity,
            String organiserEmail) {

        User organiser = userRepository.findByEmail(organiserEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (organiser.getRole() != Role.ORGANISER) {
            throw new AccessDeniedException(
                    "Only organisers can create ticket categories");
        }

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        if (!event.getOrganiser().getId().equals(organiser.getId())) {
            throw new AccessDeniedException(
                    "You can only manage ticket categories for your own events");
        }

        if (event.getStatus() != EventStatus.APPROVED && event.getStatus() != EventStatus.PUBLISHED) {
            throw new IllegalStateException(
                    "Ticket categories can only be created for approved or published events");
        }

        if (name == null || name.isBlank() || name.length() > 100) {
            throw new IllegalArgumentException("Enter a valid category name");
        }

        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Ticket price cannot be negative");
        }

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Ticket quantity must be greater than zero");
        }

        if (categoryRepository.existsByEventAndNameIgnoreCase(event, name.trim())) {
            throw new IllegalArgumentException(
                    "This ticket category already exists for the event");
        }

        TicketCategory category = new TicketCategory();
        category.setEvent(event);
        category.setName(name.trim());
        category.setDescription(description);
        category.setPrice(price);
        category.setTotalQuantity(quantity);
        category.setAvailableQuantity(quantity);

        return categoryRepository.save(category);
    }

    @Transactional
    public TicketCategoryResponse createCategory(
            Long eventId,
            TicketCategoryRequest request,
            String organiserEmail) {
        TicketCategory saved = createCategory(
                eventId,
                request.name(),
                request.description(),
                request.price(),
                request.quantity(),
                organiserEmail
        );
        return toResponse(saved);
    }

    @Transactional
    public TicketCategoryResponse updateCategory(
            Long eventId,
            Long categoryId,
            TicketCategoryRequest request,
            String organiserEmail) {

        User organiser = userRepository.findByEmail(organiserEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (organiser.getRole() != Role.ORGANISER) {
            throw new AccessDeniedException("Only organisers can update ticket categories");
        }

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        if (!event.getOrganiser().getId().equals(organiser.getId())) {
            throw new AccessDeniedException("You can only manage ticket categories for your own events");
        }

        if (event.getStatus() != EventStatus.APPROVED && event.getStatus() != EventStatus.PUBLISHED) {
            throw new IllegalStateException("Ticket categories can only be updated for approved or published events");
        }

        TicketCategory category = categoryRepository.findByIdForUpdate(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket category not found: " + categoryId));

        if (!category.getEvent().getId().equals(event.getId())) {
            throw new IllegalArgumentException("Ticket category does not belong to this event");
        }

        String trimmedName = request.name().trim();
        if (!category.getName().equalsIgnoreCase(trimmedName)
                && categoryRepository.existsByEventAndNameIgnoreCase(event, trimmedName)) {
            throw new IllegalArgumentException("This ticket category already exists for the event");
        }

        int soldQuantity = category.getTotalQuantity() - category.getAvailableQuantity();
        if (request.quantity() < soldQuantity) {
            throw new IllegalArgumentException(
                    "Total quantity cannot be less than already sold tickets (" + soldQuantity + ")");
        }

        category.setName(trimmedName);
        category.setDescription(request.description());
        category.setPrice(request.price());
        category.setTotalQuantity(request.quantity());
        category.setAvailableQuantity(request.quantity() - soldQuantity);

        return toResponse(categoryRepository.save(category));
    }

    @Transactional(readOnly = true)
    public List<TicketCategory> getCategories(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        return categoryRepository.findByEvent(event);
    }

    @Transactional(readOnly = true)
    public List<TicketCategoryResponse> getCategoryResponses(Long eventId) {
        return getCategories(eventId).stream()
                .map(this::toResponse)
                .toList();
    }

    private TicketCategoryResponse toResponse(TicketCategory category) {
        return new TicketCategoryResponse(
                category.getId(),
                category.getEvent().getId(),
                category.getName(),
                category.getDescription(),
                category.getPrice(),
                category.getTotalQuantity(),
                category.getAvailableQuantity()
        );
    }
}
