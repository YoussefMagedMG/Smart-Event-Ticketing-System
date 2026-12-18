package payment;

public interface RefundPolicy {
    double calculateRefund(double amountPaid);
}
