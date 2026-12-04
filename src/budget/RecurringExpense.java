package budget;

//Represents a repeating expense
public class RecurringExpense extends Expense {

    //Number of days between consecutive billing cycles (e.g., 30 for monthly)
    private int billingCycleDays;
    //Indicates whether the charge renews automatically at the end of each cycle.
    private boolean autoRenew;

    //Constructors
    public RecurringExpense() {
        super();
        super.setTransactionId("EXP-100");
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

    //Returns the billing cycle length in days, defaulting to 30 if invalid
    public int getBillingCycleDays() {
        return billingCycleDays > 0 ? billingCycleDays : 30;
    }

    public void setBillingCycleDays(int days) {
        if (days <= 0) {
            throw new IllegalArgumentException("Billing cycle days must be greater than zero.");
        }
        this.billingCycleDays = days;
    }

    //Returns whether this recurring expense renews automatically
    public boolean isAutoRenew() {
        return autoRenew;
    }

    //Sets the auto-renewal flag for this expense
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


    //Similar function as the other classes
    @Override
    public void setTransactionId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty.");
        }
        String trimmed = id.trim().toUpperCase();
        if (!trimmed.matches("^EXP-1\\d{2}$")) {
            throw new IllegalArgumentException(
                    "Invalid Recurring Expense ID '" + trimmed + "'. Expected format: EXP-1## (e.g., EXP-101).");
        }
        super.setTransactionId(trimmed);
    }

    //Appends billing cycle, auto-renewal status, and projected annualized cost
    //to the base expense summary.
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