import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Day 8 (Task 2) - Try-With-Resources:
 * Demonstrates automatic closing of standard NIO streams and custom AutoCloseable
 * resources, reverse close ordering, and suppressed exceptions.
 */
public class TryWithResourcesApp {

    public static class AuditSession implements AutoCloseable {
        private final String sessionName;
        private final boolean failOnClose;

        public AuditSession(String sessionName, boolean failOnClose) {
            this.sessionName = sessionName;
            this.failOnClose = failOnClose;
            System.out.println("  [OPEN] AuditSession: " + sessionName);
        }

        public void recordAction(String action) {
            System.out.println("  [ACTION] (" + sessionName + ") " + action);
        }

        @Override
        public void close() throws IOException {
            System.out.println("  [CLOSE] AuditSession: " + sessionName);
            if (failOnClose) {
                throw new IOException("Simulated close failure in " + sessionName);
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("        DAY 8 / TASK 2: TRY-WITH-RESOURCES          ");
        System.out.println("====================================================");

        // 1. Standard file I/O using try-with-resources on an isolated temp file
        Path tempReport = null;
        try {
            tempReport = Files.createTempFile("day8-ticket-audit-", ".txt");
            try (BufferedWriter writer = Files.newBufferedWriter(tempReport, StandardCharsets.UTF_8)) {
                writer.write("EVT-101 | Confirmed: 42");
                writer.newLine();
                writer.write("EVT-102 | Confirmed: 18");
            }

            System.out.println("--- Reading back temp report via try-with-resources ---");
            try (BufferedReader reader = Files.newBufferedReader(tempReport, StandardCharsets.UTF_8)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("  Read line: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("I/O Error: " + e.getMessage());
        } finally {
            if (tempReport != null) {
                try {
                    Files.deleteIfExists(tempReport);
                } catch (IOException ignored) {
                }
            }
        }

        // 2. Multiple custom AutoCloseables: closed in reverse order (Second -> First)
        System.out.println("\n--- Reverse Close Order & Suppressed Exception Demo ---");
        try (AuditSession first = new AuditSession("DB-Connection", false);
             AuditSession second = new AuditSession("File-Audit-Stream", true)) {
            first.recordAction("Validated ticket #TKT-101");
            second.recordAction("Writing audit entry");
            throw new IllegalStateException("Primary business error inside try block");
        } catch (Exception primary) {
            System.out.println("  [CAUGHT PRIMARY] " + primary.getClass().getSimpleName()
                    + ": " + primary.getMessage());
            for (Throwable suppressed : primary.getSuppressed()) {
                System.out.println("  [SUPPRESSED] " + suppressed.getClass().getSimpleName()
                        + ": " + suppressed.getMessage());
            }
        }
    }
}
