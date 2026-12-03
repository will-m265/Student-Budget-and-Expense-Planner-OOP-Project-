package src;

public class RecurringExpense extends Expense {

    private int billingCycleDays;
    private boolean autoRenew;


    public RecurringExpense() {
        super();
        super.setTransactionId("EXP-000");
        this.billingCycleDays = 30;
        this.autoRenew = false;
    }


    public RecurringExpense(String paymentMethod, String transactionId, double amount, String date,
                            String transactionDescription, Category category, int billingCycleDays,
                            boolean autoRenew) {
                            super(paymentMethod, transactionId, amount, date, transactionDescription, category);
                            this.billingCycleDays = 30;
                            setBillingCycleDays(billingCycleDays);
                            setAutoRenew(autoRenew);
    }


    public int getBillingCycleDays() {
        return billingCycleDays > 0 ? billingCycleDays : 30;
    }

    public void setBillingCycleDays(int days) {
        if (days <= 0) {
            throw new IllegalArgumentException("Billing cycle days must be greater than zero.");
            }
            this.billingCycleDays = days;
        }

    
    public boolean isAutoRenew() {
        return autoRenew;
    }

    public void setAutoRenew(boolean autoRenew) {
        this.autoRenew = autoRenew;
    }

    //Calculates the users year-end cost of the expense they are adding to the list
    public double getAnnualizedCost() {
        if (billingCycleDays <= 0) {
            throw new IllegalStateException("Billing cycle days must be positive to calculate annualized cost.");
        }
        return (365.0 / billingCycleDays) * getAmount();
    }


    @Override
    public void setTransactionId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty.");
        }
        String trimmed = id.trim();
        if (!trimmed.matches("^EXP-1\\d{2}$")) {
            throw new IllegalArgumentException(
                    "Invalid Recurring Expense ID '" + trimmed + "'. Expected format: EXP-1## (e.g., EXP-101).");
        }
        super.setTransactionId(trimmed);
    }

    @Override
    public String getSummary() {
        return super.getSummary() + String.format(" | Cycle: %d days | Auto-Renew: %b | Annualized: GHS %.2f",
                getBillingCycleDays(), isAutoRenew(), getAnnualizedCost());
    }

    @Override
    public String getTransactionType() {
        return "Recurring Expense";
    }
}