package src;

public class RecurringExpense extends Expense {

    private int billingCycleDays;
    private boolean autoRenew;


    public RecurringExpense() {
        super();
        this.billingCycleDays = 30;
        this.autoRenew = false;
    }


    public RecurringExpense(String paymentMethod, String transactionId, double amount, String date,
                            String transactionDescription, Category category, int billingCycleDays,
                           boolean autoRenew) {
                            super(paymentMethod, transactionId, amount, date, transactionDescription, category);
                            
                            if (billingCycleDays <= 0) {
                                throw new IllegalArgumentException(
                                    "Billing cycle days must be greater than zero.");
                                }
                                
                                this.billingCycleDays = billingCycleDays;
                                this.autoRenew = autoRenew;
                            }


    public int getBillingCycleDays() {
        return billingCycleDays;
    }

    public void setBillingCycleDays(int billingCycleDays) {
        if (billingCycleDays <= 0) {
            throw new IllegalArgumentException(
                "Billing cycle days must be greater than zero.");
            }
            
            this.billingCycleDays = billingCycleDays;
        }

    
    public boolean isAutoRenew() {
        return autoRenew;
    }

    public void setAutoRenew(boolean autoRenew) {
        this.autoRenew = autoRenew;
    }

//this calculation still needs clarity
    public double getAnnualizedCost() {
        return  (365.0 / getBillingCycleDays() * getAmount());
    }


    @Override
    public String getTransactionType() {
        return "Recurring Expense";
    }



}