package budget;

//Represents a non-recurring purchase
public class OneTimeExpense extends Expense{

    // Name of the merchant or business where the purchase occurred.
    private String vendor;
    //Indicates whether this purchase was a necessity
    private boolean isEssential;

   //Constructors
    public OneTimeExpense(){
        super();
        super.setTransactionId("EXP-200");
        this.vendor = "UNKNOWN VENDOR";
        this.isEssential = false;
    }

    public OneTimeExpense(String paymentMethod, String transactionId, double amount, String date,
            String transactionDescription, Category category, String vendor, boolean isEssential) {
        super(paymentMethod, transactionId, amount, date, transactionDescription, category);
        this.vendor = "UNKNOWN VENDOR";
        setVendor(vendor);
        setEssential(isEssential);
    }

    public String getVendor() {
        return (vendor != null && !vendor.trim().isEmpty()) ? vendor : "UNKNOWN VENDOR";
    }

    public void setVendor(String vendor) {
        if (vendor == null || vendor.trim().isEmpty()) {
            throw new IllegalArgumentException("Vendor cannot be null or empty");
        }
        this.vendor = vendor.trim().toUpperCase();
    }

    //Returns whether this purchase is marked as essential.
    public boolean isEssential() {
        return isEssential;
    }

    public void setEssential(boolean isEssential) {
        this.isEssential = isEssential;
    }

    //Validates and sets the OneTimeExpense ID, enforcing EXP-2## as the format
    @Override
    public void setTransactionId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty.");
        }
        String trimmed = id.trim().toUpperCase();
        if (!trimmed.matches("^EXP-2\\d{2}$")) {
            throw new IllegalArgumentException(
                    "Invalid One-Time Expense ID '" + trimmed + "'. Expected format: EXP-2## (e.g., EXP-201).");
        }
        super.setTransactionId(trimmed);
    }

    //Runs standard expense alerts and appends an extra reminder whenever an alert is triggered by a non-essential
    // purchase.
    @Override
    public void checkAlerts() {
        super.checkAlerts();
        if (!isEssential() && hasAnyAlert()) {
            System.out.printf("   -> Note: Alert triggered by a non-essential purchase (\"%s\" at %s).%n",
                    getTransactionDescription(), getVendor());
        }
    }

    //Appends the vendor name and essential status to the base expense summary
    @Override
    public String getSummary() {
        return super.getSummary() + String.format(" | Vendor: %s | Essential: %b",
                getVendor(), isEssential());
    }

    @Override
    public String getTransactionType(){
        return "One-Time Expense";
    }

}