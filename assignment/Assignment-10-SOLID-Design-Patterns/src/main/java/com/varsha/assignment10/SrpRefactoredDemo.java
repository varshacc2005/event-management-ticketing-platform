package com.varsha.assignment10;

public class SrpRefactoredDemo {

    // 1. SRP: Validation only
    public static class StudentValidator {
        public void validate(String email) {
            if (email == null || !email.contains("@")) {
                throw new IllegalArgumentException("Invalid email");
            }
        }
    }

    // 2. SRP + DIP: Repository abstraction
    public interface StudentRepository {
        void save(String email, double fee);
    }

    // 3. SRP + DIP: Notification abstraction
    public interface EmailNotifier {
        void sendWelcome(String email);
    }

    // 4. Strategy Pattern: Interchangeable fee algorithms
    public interface PricingStrategy {
        double calculateFee(double baseFee);
    }

    public static class RegularPricing implements PricingStrategy {
        public double calculateFee(double baseFee) { return baseFee; }
    }

    public static class ScholarshipPricing implements PricingStrategy {
        public double calculateFee(double baseFee) { return baseFee * 0.5; }
    }

    // 5. Service using Constructor Injection (DIP)
    public static class StudentRegistrationService {
        private final StudentValidator validator;
        private final StudentRepository repository;
        private final EmailNotifier notifier;
        private final PricingStrategy pricingStrategy;

        public StudentRegistrationService(
                StudentValidator validator,
                StudentRepository repository,
                EmailNotifier notifier,
                PricingStrategy pricingStrategy) {
            this.validator = validator;
            this.repository = repository;
            this.notifier = notifier;
            this.pricingStrategy = pricingStrategy;
        }

        public void register(String email, double baseFee) {
            validator.validate(email);
            double finalFee = pricingStrategy.calculateFee(baseFee);
            repository.save(email, finalFee);
            notifier.sendWelcome(email);
        }
    }
}
