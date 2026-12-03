# Day 12: Functional Programming and Streams API

## Objective
Implement a practical **Product Filtering Engine** demonstrating Java functional interfaces, lambda expressions, method references, Stream pipelines, the `Collectors` API, and parallel stream awareness.

## Concepts Covered
- **Functional Interfaces:** `Supplier<List<Product>>`, composable `Predicate<Product>` (`.and()`), `Function<Product, String>`, and `Consumer<String>`.
- **Lambdas & Method References:** `Product::isInStock`, `Product::getPrice`, `System.out::println`.
- **Stream Creation:** `List.stream()`, `Stream.of(...)`, and `Arrays.stream(...)`.
- **Intermediate & Terminal Operations:** `filter`, `sorted` (`Comparator.comparingDouble`), `map`, `distinct`, `count`, `forEach`, `sum`.
- **Collectors API:** `groupingBy`, `partitioningBy`, `summarizingDouble`, `joining`, and `toMap`.
- **Parallel Stream Awareness:** Demonstrates stateless associative reduction (`parallelStream()...sum()`) and documents thread-safety and ForkJoin overhead caveats.

## Files Included
- [`Task-1/Product.java`](Task-1/Product.java) — Immutable product domain model.
- [`Task-1/ProductFilterEngine.java`](Task-1/ProductFilterEngine.java) — Complete filtering, analytics, and collection engine.
- [`USAGE.md`](USAGE.md)

## Implementation Overview
`ProductFilterEngine` loads 8 catalog items via a `Supplier`, filters in-stock items rated `>= 4.2` priced `<= INR 5000`, groups products by category, partitions by stock status, computes `DoubleSummaryStatistics`, builds an ID-to-price `Map`, and calculates total inventory valuation with a stateless parallel stream reduction.

## Expected Output
Prints sorted recommended products, category groupings, stock partition counts (`7` in stock / `1` out of stock), min/avg/max price statistics, `PRD-04` map lookup, and total inventory value.

## Compilation and Execution Instructions
See [`USAGE.md`](USAGE.md).
