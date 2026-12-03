import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Day 8 (Task 1) - Generics:
 * Demonstrates generic classes, generic methods, bounded type parameters,
 * and wildcards (?, ? extends T, ? super T - PECS).
 */
public class GenericsRepositoryApp {

    public interface Identifiable<ID> {
        ID getId();
    }

    public static class TicketRecord implements Identifiable<String>, Comparable<TicketRecord> {
        private final String id;
        private final double price;

        public TicketRecord(String id, double price) {
            this.id = id;
            this.price = price;
        }

        @Override
        public String getId() {
            return id;
        }

        public double getPrice() {
            return price;
        }

        @Override
        public int compareTo(TicketRecord other) {
            return Double.compare(this.price, other.price);
        }

        @Override
        public String toString() {
            return id + " (INR " + price + ")";
        }
    }

    /**
     * Generic repository class constrained by bounded type parameter <T extends Identifiable<ID>>.
     */
    public static class Repository<ID, T extends Identifiable<ID>> {
        private final Map<ID, T> store = new HashMap<>();

        public void save(T entity) {
            store.put(entity.getId(), entity);
        }

        public T findById(ID id) {
            return store.get(id);
        }

        public List<T> findAll() {
            return new ArrayList<>(store.values());
        }
    }

    // Generic method with bounded Comparable<T>
    public static <T extends Comparable<T>> T findMax(List<T> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("List must not be empty.");
        }
        T max = items.get(0);
        for (T item : items) {
            if (item.compareTo(max) > 0) {
                max = item;
            }
        }
        return max;
    }

    // Upper-bounded wildcard (? extends Number) -> Producer Extends (read-only numeric values)
    public static double sumNumbers(List<? extends Number> numbers) {
        double sum = 0.0;
        for (Number n : numbers) {
            sum += n.doubleValue();
        }
        return sum;
    }

    // Lower-bounded wildcard (? super Integer) -> Consumer Super (safe writes of Integer)
    public static void appendDefaultSeats(List<? super Integer> target, int count) {
        for (int i = 1; i <= count; i++) {
            target.add(i * 10);
        }
    }

    // Unbounded wildcard (?) -> accepts List of any type
    public static void printItems(String label, List<?> items) {
        System.out.println(label + ": " + items);
    }

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("     DAY 8 / TASK 1: GENERICS, BOUNDS & WILDCARDS   ");
        System.out.println("====================================================");

        Repository<String, TicketRecord> repo = new Repository<>();
        repo.save(new TicketRecord("TKT-101", 999.0));
        repo.save(new TicketRecord("TKT-102", 2499.0));
        repo.save(new TicketRecord("TKT-103", 1499.0));

        System.out.println("Lookup TKT-102: " + repo.findById("TKT-102"));
        System.out.println("Most expensive ticket (generic bounded max): " + findMax(repo.findAll()));

        List<Integer> intPrices = List.of(500, 1200, 800);
        List<Double> doublePrices = List.of(499.50, 1999.50);
        System.out.println("\nUpper-bounded sum (List<Integer>): " + sumNumbers(intPrices));
        System.out.println("Upper-bounded sum (List<Double>) : " + sumNumbers(doublePrices));

        List<Number> numberBuffer = new ArrayList<>();
        appendDefaultSeats(numberBuffer, 3); // List<Number> is a supertype of Integer
        printItems("Lower-bounded append target", numberBuffer);
        printItems("Unbounded wildcard list", repo.findAll());
    }
}
