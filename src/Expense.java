package src;

public class Expense extends Transaction {
    private String paymentMethod;

    public Expense(){
        super();
    }

    public Expense(String paymentMethod, String transactionId, double amount, String date,
                   String transactionDescription, Category category) {
        super(transactionId, amount, date, transactionDescription, category);
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    @Override
    public String getTransactionType(){
        System.out.println("The transaction type is: Expense");
        return "Expense";
    }

    @Override 
    public double calculateEffectiveAmount() {
        return -getAmount();
    }
    
}
