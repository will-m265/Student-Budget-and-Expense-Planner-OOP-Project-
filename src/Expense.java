package src;

public class Expense extends Transaction {
    private static double alertThreshold = 100.0;
    private String paymentMethod;

    public Expense(){
        super();
        this.paymentMethod = "Cash";
    }

    public Expense(String paymentMethod, String transactionId, double amount, String date,
                   String transactionDescription, Category category) {
        super(transactionId, amount, date, transactionDescription, category);
        setPaymentMethod(paymentMethod);
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method cannot be null or empty.");
        }
        this.paymentMethod = paymentMethod.trim();
    }

    public static double getAlertThreshold() {
        return alertThreshold;
    }

    public static void setAlertThreshold(double threshold) {
        if (threshold < 0) {
            throw new IllegalArgumentException("Alert threshold cannot be negative: " + threshold);
        }
        alertThreshold = threshold;
    }

    public static String evaluateBalanceAlert(double netBalance) {
        if (netBalance < 0) {
            return String.format("Available funds have been exceeded: %.2f", netBalance);
        }else if (netBalance <= alertThreshold) {
            return String.format("Your net balance (GHS%.2f) is at or below your threshold (GHS%.2f).", netBalance,
                    alertThreshold);
        }
        return null;
    }

    public String getBalanceAlert(double netBalance) {
        return evaluateBalanceAlert(netBalance);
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
