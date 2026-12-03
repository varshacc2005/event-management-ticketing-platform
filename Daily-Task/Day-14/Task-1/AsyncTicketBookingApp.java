import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Day 14 (Task 1) - Concurrency Essentials:
 * Demonstrates ExecutorService with Callable/Future (including timeout handling)
 * and non-blocking CompletableFuture pipelines (supplyAsync, thenCombine, allOf, exceptionally).
 *
 * Requires JDK 11+ (verified on JDK 17).
 */
public class AsyncTicketBookingApp {

    public static void main(String[] args) {
        System.out.println("=== Day 14 / Task 1: Callable, Future & CompletableFuture ===");

        runCallableAndFutureDemo();
        runCompletableFuturePipeline();
    }

    private static void runCallableAndFutureDemo() {
        System.out.println("\n--- 1. ExecutorService + Callable + Future ---");
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Callable<String> seatCheckTask = () -> {
                Thread.sleep(120);
                return "Seat A-14 reserved on [" + Thread.currentThread().getName() + "]";
            };

            Callable<Double> taxLookupTask = () -> {
                Thread.sleep(80);
                return 0.18;
            };

            Future<String> seatFuture = executor.submit(seatCheckTask);
            Future<Double> taxFuture = executor.submit(taxLookupTask);

            String seatResult = seatFuture.get(2, TimeUnit.SECONDS);
            double gstRate = taxFuture.get(2, TimeUnit.SECONDS);
            System.out.println("  " + seatResult);
            System.out.printf("  Computed GST rate asynchronously: %.0f%%%n", gstRate * 100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("  Task interrupted: " + e.getMessage());
        } catch (ExecutionException | TimeoutException e) {
            System.out.println("  Task failed or timed out: " + e.getMessage());
        } finally {
            executor.shutdown();
        }
    }

    private static void runCompletableFuturePipeline() {
        System.out.println("\n--- 2. CompletableFuture Async Composition & Recovery ---");

        CompletableFuture<String> paymentFuture = CompletableFuture.supplyAsync(() -> {
            sleepQuietly(100);
            return "PAY-TXN-8841";
        });

        CompletableFuture<String> qrFuture = CompletableFuture.supplyAsync(() -> {
            sleepQuietly(90);
            return "QR-EVT101-VIP";
        });

        // Combine two independent async results once both complete
        CompletableFuture<String> confirmationFuture = paymentFuture.thenCombine(
                qrFuture,
                (txnId, qrCode) -> "Issued Pass -> Txn: " + txnId + " | Token: " + qrCode
        );

        // Demonstrate asynchronous error recovery with exceptionally()
        CompletableFuture<String> riskyNotification = CompletableFuture.<String>supplyAsync(() -> {
            throw new IllegalStateException("SMTP gateway temporarily unavailable");
        }).exceptionally(ex -> "Fallback SMS queued (recovered from: " + ex.getCause().getMessage() + ")");

        CompletableFuture.allOf(confirmationFuture, riskyNotification).join();

        System.out.println("  " + confirmationFuture.join());
        System.out.println("  " + riskyNotification.join());
    }

    private static void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
