/**
 * Custom CHECKED exception (extends Exception) for insufficient wallet balance.
 * Callers are forced by the compiler to handle or declare this exception.
 */
public class InsufficientBalanceException extends Exception {
    private final double requiredAmount;
    private final double availableBalance;

    public InsufficientBalanceException(double requiredAmount, double availableBalance) {
        super(String.format("Insufficient balance: required INR %.2f, available INR %.2f",
                requiredAmount, availableBalance));
        this.requiredAmount = requiredAmount;
        this.availableBalance = availableBalance;
    }

    public double getRequiredAmount() {
        return requiredAmount;
    }

    public double getAvailableBalance() {
        return availableBalance;
    }
}
