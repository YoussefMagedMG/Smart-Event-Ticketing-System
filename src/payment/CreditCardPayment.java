package payment;

public class CreditCardPayment implements Payable , Refundable {
    private String cardNumber;
    public CreditCardPayment(String cardNumber){
        this.cardNumber = cardNumber;
        }
        @Override
        public boolean pay(double amount){
        if (cardNumber != null && cardNumber.matches("[0-9]{16}")){
            return true;
        }
        else{
            return false;
        }
        }
        @Override
        public void refund (double amount){
            System.out.println("Refunded: " + amount);
        }
}
