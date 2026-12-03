/**
 * Immutable product domain model used by ProductFilterEngine.
 */
public class Product {
    private final String id;
    private final String name;
    private final String category;
    private final double price;
    private final double rating;
    private final int stockCount;

    public Product(String id, String name, String category, double price, double rating, int stockCount) {
        if (id == null || id.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product ID and name must not be blank.");
        }
        if (price < 0 || rating < 0 || rating > 5 || stockCount < 0) {
            throw new IllegalArgumentException("Invalid numeric product attribute.");
        }
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.rating = rating;
        this.stockCount = stockCount;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public double getRating() {
        return rating;
    }

    public int getStockCount() {
        return stockCount;
    }

    public boolean isInStock() {
        return stockCount > 0;
    }

    @Override
    public String toString() {
        return String.format("%-7s | %-22s | %-12s | INR %8.2f | Rating: %.1f | Stock: %d",
                id, name, category, price, rating, stockCount);
    }
}
