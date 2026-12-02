package src;


public class OneTimeExpense extends Expense{

    private String vendor;
    private boolean isEssential;

    public OneTimeExpense(){
        super();
    }

    public OneTimeExpense(String paymentMethod, String transactionId, double amount, String date,
            String transactionDescription, Category category, String vendor, boolean isEssential) {
        super(paymentMethod, transactionId, amount, date, transactionDescription, category);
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
    public String getBalanceAlert(double netBalance) {
        String alert = super.getBalanceAlert(netBalance);
        if (alert != null && !isEssential ) {
            return alert + String.format("%n   -> Note: This alert was triggered by a non-essential expense" +
                            " (\"%s\" at %s).",
                    getTransactionDescription(), getVendor());
        }
        return alert;
    }

    @Override
    public String getTransactionType(){
        return "One-Time Expense";
    }

}