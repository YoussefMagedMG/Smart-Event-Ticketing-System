package payment;

public class WalletPayment implements Payable , Refundable {
    private double balance;
    public WalletPayment(double balance){
        this.balance = balance;
    }
    @Override
    public boolean pay(double amount){
        if (balance >= amount){
            balance -= amount;
            return true;
        }
        else{
            return false;
        }
    }
    @Override
    public void refund(double amount){
        balance += amount;
    }
}
