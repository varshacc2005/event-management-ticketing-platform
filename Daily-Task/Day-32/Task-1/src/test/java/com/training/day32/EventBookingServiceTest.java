package com.training.day32;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventBookingServiceTest {

    interface TicketRepo {
        Optional<Integer> findAvailableSeats(Long eventId);
        void saveBooking(Long eventId, int seats);
    }

    static class BookingService {
        private final TicketRepo repo;
        BookingService(TicketRepo repo) { this.repo = repo; }

        int book(Long eventId, int seats) {
            if (seats <= 0) throw new IllegalArgumentException("Seats must be positive");
            int available = repo.findAvailableSeats(eventId)
                    .orElseThrow(() -> new IllegalStateException("Event not found"));
            if (seats > available) throw new IllegalStateException("Not enough seats");
            repo.saveBooking(eventId, seats);
            return available - seats;
        }
    }

    @Mock
    private TicketRepo ticketRepo;

    @InjectMocks
    private BookingService bookingService;

    @Captor
    private ArgumentCaptor<Integer> seatsCaptor;

    @BeforeEach
    void setUp() {
        // Runs before each test
    }

    @Test
    @DisplayName("Should book seats and verify repository interaction")
    void shouldBookSeatsSuccessfully() {
        // Arrange
        when(ticketRepo.findAvailableSeats(1L)).thenReturn(Optional.of(10));

        // Act
        int remaining = bookingService.book(1L, 3);

        // Assert
        assertEquals(7, remaining);
        verify(ticketRepo, times(1)).saveBooking(eq(1L), seatsCaptor.capture());
        assertEquals(3, seatsCaptor.getValue());
    }

    @ParameterizedTest
    @CsvSource({"10, 2, 8", "5, 5, 0"})
    void shouldCalculateRemainingSeats(int available, int requested, int expectedRemaining) {
        when(ticketRepo.findAvailableSeats(1L)).thenReturn(Optional.of(available));
        assertEquals(expectedRemaining, bookingService.book(1L, requested));
    }

    @Test
    void shouldThrowWhenNotEnoughSeats() {
        when(ticketRepo.findAvailableSeats(1L)).thenReturn(Optional.of(2));
        assertThrows(IllegalStateException.class, () -> bookingService.book(1L, 5));
        verify(ticketRepo, never()).saveBooking(anyLong(), anyInt());
    }
}
