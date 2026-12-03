import java.util.Arrays;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Day 12 - Functional Programming and Streams API:
 * Practical Product Filtering Engine demonstrating lambdas, Predicate, Function,
 * Consumer, Supplier, method references, stream creation, intermediate/terminal ops,
 * Collectors API, and parallel stream awareness.
 */
public class ProductFilterEngine {

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("   DAY 12: FUNCTIONAL PROGRAMMING & STREAMS ENGINE  ");
        System.out.println("====================================================");

        // 1. Supplier: lazily provides the product catalog
        Supplier<List<Product>> catalogSupplier = ProductFilterEngine::loadCatalog;
        List<Product> catalog = catalogSupplier.get();

        // 2. Predicate composition & Lambda expressions
        Predicate<Product> isInStock = Product::isInStock;
        Predicate<Product> isHighlyRated = p -> p.getRating() >= 4.2;
        Predicate<Product> isAffordable = p -> p.getPrice() <= 5000.0;
        Predicate<Product> recommendedFilter = isInStock.and(isHighlyRated).and(isAffordable);

        // 3. Function & Consumer with Method References
        Function<Product, String> summaryFormatter =
                p -> String.format("  * %-22s [%-11s] -> INR %.2f (%.1f*)",
                        p.getName(), p.getCategory(), p.getPrice(), p.getRating());
        Consumer<String> printer = System.out::println;

        System.out.println("--- 1. Filtered & Sorted Recommended Products (<= INR 5000, Rating >= 4.2) ---");
        catalog.stream()
                .filter(recommendedFilter)
                .sorted(Comparator.comparingDouble(Product::getRating).reversed()
                        .thenComparingDouble(Product::getPrice))
                .map(summaryFormatter)
                .forEach(printer);

        // 4. Stream Creation from multiple sources (Stream.of & Arrays.stream)
        long featuredCategoryCount = Stream.of("Electronics", "Audio", "Accessories")
                .distinct()
                .count();
        double[] sampleTaxes = {0.05, 0.12, 0.18};
        double maxTax = Arrays.stream(sampleTaxes).max().orElse(0.0);
        System.out.printf("%nStream sources -> Featured categories: %d | Max tax rate: %.0f%%%n",
                featuredCategoryCount, maxTax * 100);

        // 5. Collectors API: groupingBy, partitioningBy, summarizingDouble, joining, toMap
        System.out.println("\n--- 2. Grouped by Category (Collectors.groupingBy) ---");
        Map<String, List<Product>> byCategory = catalog.stream()
                .collect(Collectors.groupingBy(Product::getCategory));
        byCategory.forEach((cat, items) ->
                System.out.println("  " + cat + " (" + items.size() + " items) -> "
                        + items.stream().map(Product::getName).collect(Collectors.joining(", "))));

        Map<Boolean, Long> stockPartition = catalog.stream()
                .collect(Collectors.partitioningBy(Product::isInStock, Collectors.counting()));
        System.out.println("\nStock Partition -> In Stock: " + stockPartition.get(true)
                + " | Out of Stock: " + stockPartition.get(false));

        DoubleSummaryStatistics priceStats = catalog.stream()
                .collect(Collectors.summarizingDouble(Product::getPrice));
        System.out.printf("Price Stats -> Count=%d, Min=INR %.2f, Avg=INR %.2f, Max=INR %.2f%n",
                priceStats.getCount(), priceStats.getMin(), priceStats.getAverage(), priceStats.getMax());

        Map<String, Double> idToPriceMap = catalog.stream()
                .collect(Collectors.toMap(Product::getId, Product::getPrice));
        System.out.println("ID->Price lookup (PRD-04): INR " + idToPriceMap.get("PRD-04"));

        // 6. Parallel Stream Awareness:
        // Safe usage: stateless, associative reduction without mutating shared external state.
        // Note: For small datasets (< ~10k elements), sequential streams often outperform parallel
        // streams due to ForkJoinPool splitting overhead; use parallelStream() only when profiled.
        double totalInventoryValue = catalog.parallelStream()
                .filter(Product::isInStock)
                .mapToDouble(p -> p.getPrice() * p.getStockCount())
                .sum();
        System.out.printf("%nParallel reduction -> Total In-Stock Inventory Value: INR %.2f%n",
                totalInventoryValue);
    }

    private static List<Product> loadCatalog() {
        return List.of(
                new Product("PRD-01", "Mechanical Keyboard", "Electronics", 3499.0, 4.7, 15),
                new Product("PRD-02", "Wireless Mouse", "Electronics", 1499.0, 4.3, 30),
                new Product("PRD-03", "Studio Headphones", "Audio", 6999.0, 4.8, 8),
                new Product("PRD-04", "USB-C Hub 7-in-1", "Accessories", 2199.0, 4.5, 22),
                new Product("PRD-05", "Bluetooth Speaker", "Audio", 2999.0, 4.1, 0),
                new Product("PRD-06", "Laptop Stand", "Accessories", 1299.0, 4.4, 19),
                new Product("PRD-07", "4K Monitor 27-inch", "Electronics", 24999.0, 4.6, 5),
                new Product("PRD-08", "Noise Canceling Mic", "Audio", 4499.0, 4.6, 12)
        );
    }
}
