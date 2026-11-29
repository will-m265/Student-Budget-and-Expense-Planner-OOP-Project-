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
        this.vendor = vendor;
        this.isEssential = isEssential;
    }

    public String getVendor() {
        return vendor;
    }

    public void setVendor(String vendor) {
        this.vendor = vendor;
    }

    public boolean isEssential() {
        return isEssential;
    }

    public void setEssential(boolean isEssential) {
        this.isEssential = isEssential;
    }

    @Override
    public String getTransactionType(){
        System.out.println("The transaction type is: One-Time Expense");
        return "One-Time Expense";
    }

}
