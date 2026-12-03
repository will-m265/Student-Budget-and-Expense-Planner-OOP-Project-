package src;


public class OneTimeExpense extends Expense{

    private String vendor;
    private boolean isEssential;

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
        return (vendor != null && !vendor.trim().isEmpty()) ? vendor : "Unknown Vendor";
    }

    public void setVendor(String vendor) {
        if (vendor == null || vendor.trim().isEmpty()) {
            throw new IllegalArgumentException("Vendor cannot be null or empty");
        }
        this.vendor = vendor.trim().toUpperCase();
    }

    public boolean isEssential() {
        return isEssential;
    }

    public void setEssential(boolean isEssential) {
        this.isEssential = isEssential;
    }

    @Override
    public void setTransactionId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty.");
        }
        String trimmed = id.trim();
        if (!trimmed.matches("^EXP-2\\d{2}$")) {
            throw new IllegalArgumentException(
                    "Invalid One-Time Expense ID '" + trimmed + "'. Expected format: EXP-2## (e.g., EXP-201).");
        }
        super.setTransactionId(trimmed);
    }

    @Override
    public void checkAlerts() {
        super.checkAlerts();
        if (!isEssential() && hasAnyAlert()) {
            System.out.printf("   -> Note: Alert triggered by a non-essential purchase (\"%s\" at %s).%n",
                    getTransactionDescription(), getVendor());
        }
    }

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