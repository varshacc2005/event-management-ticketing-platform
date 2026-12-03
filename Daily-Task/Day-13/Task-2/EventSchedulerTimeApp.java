import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * Day 13 (Task 2) - java.time API:
 * Demonstrates LocalDate, LocalTime, LocalDateTime, Period, Duration,
 * DateTimeFormatter, date calculations, and parse error handling.
 */
public class EventSchedulerTimeApp {

    public static void main(String[] args) {
        System.out.println("=== Day 13 / Task 2: java.time Date & Time API ===");

        // 1. LocalDate, LocalTime, and LocalDateTime construction
        LocalDate registrationDate = LocalDate.of(2026, 10, 1);
        LocalDate eventDate = LocalDate.of(2026, 12, 18);
        LocalTime gateOpenTime = LocalTime.of(9, 30);
        LocalTime keynoteStartTime = LocalTime.of(10, 15);
        LocalDateTime eventStart = LocalDateTime.of(eventDate, keynoteStartTime);
        LocalDateTime eventEnd = eventStart.plusHours(6).plusMinutes(30);

        // 2. Date formatting & parsing
        DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
        DateTimeFormatter isoDateFormatter = DateTimeFormatter.ISO_LOCAL_DATE;

        System.out.println("Registration Date : " + registrationDate.format(isoDateFormatter));
        System.out.println("Event Start       : " + eventStart.format(displayFormatter));
        System.out.println("Event End         : " + eventEnd.format(displayFormatter));

        // 3. Period (date-based difference) vs ChronoUnit.DAYS (total days)
        Period leadTime = Period.between(registrationDate, eventDate);
        long totalDaysBetween = ChronoUnit.DAYS.between(registrationDate, eventDate);
        System.out.printf("Lead Time (Period): %d month(s) and %d day(s) (Total: %d days)%n",
                leadTime.getMonths(), leadTime.getDays(), totalDaysBetween);

        // 4. Duration (time-based difference)
        Duration checkInWindow = Duration.between(gateOpenTime, keynoteStartTime);
        Duration totalEventDuration = Duration.between(eventStart, eventEnd);
        System.out.println("Gate Check-In Window : " + checkInWindow.toMinutes() + " minutes");
        System.out.println("Total Event Duration : " + totalEventDuration.toHours() + "h "
                + (totalEventDuration.toMinutes() % 60) + "m");

        // 5. Safe user date parsing with DateTimeParseException handling
        String validInput = "2026-12-18";
        String badInput = "18/99/2026";
        parseAndCheckBookingDeadline(validInput, eventDate);
        parseAndCheckBookingDeadline(badInput, eventDate);
    }

    private static void parseAndCheckBookingDeadline(String rawDate, LocalDate eventDate) {
        try {
            LocalDate parsed = LocalDate.parse(rawDate, DateTimeFormatter.ISO_LOCAL_DATE);
            LocalDate earlyBirdCutoff = eventDate.minusWeeks(2);
            boolean earlyBirdEligible = !parsed.isAfter(earlyBirdCutoff);
            System.out.println("Parsed date " + parsed + " | Early-bird cutoff: "
                    + earlyBirdCutoff + " | Eligible: " + earlyBirdEligible);
        } catch (DateTimeParseException ex) {
            System.out.println("Invalid date input '" + rawDate + "' -> " + ex.getMessage());
        }
    }
}
