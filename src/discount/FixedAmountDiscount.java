package discount;
public class FixedAmountDiscount implements DiscountStrategy {
    private final double amount;

    public FixedAmountDiscount(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        this.amount = amount;
    }

    @Override
    public double apply(double originalTotal) {
        double result = originalTotal - amount;
        return result < 0 ? 0 : result;
    }
}
