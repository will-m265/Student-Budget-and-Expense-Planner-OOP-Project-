package src;


abstract class Transaction {

    //Declaring data fields for the transaction class
    private String transactionId;
    private double amount;
    private String date;
    private String transactionDescription;
    private Category category; //unique data field created from the category enum class

    //Constructors for the transaction class
    public Transaction() {
        this.transactionId = "Transaction ID Not Known";
        this.amount = 0.0;
        this.date = "No Current Date";
        this.transactionDescription = "No Current Description";
        this.category = Category.NOT_PROVIDED;
    }

    public Transaction(String transactionId, double amount, String date, String transactionDescription,
                       Category category) {
        setTransactionId(transactionId);
        setAmount(amount);
        setDate(date);
        setTransactionDescription(transactionDescription);
        setCategory(category);
    }

    //Getters and Setters for the transaction class
    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        if (transactionId == null || transactionId.isEmpty()) {
            System.out.println("Transaction ID Cannot Be Empty");
        } else {
            this.transactionId = transactionId.trim().toUpperCase();
        }
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        if  (amount <= 0) {
            System.out.println("Amount Cannot Be Zero Or Less");
        } else {
            this.amount = amount;
        }
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTransactionDescription() {
        return transactionDescription;
    }

    public void setTransactionDescription(String transactionDescription) {
        if (transactionDescription == null || transactionDescription.isEmpty()) {
            System.out.println("Transaction Description Cannot Be Empty");
        } else{
            this.transactionDescription = transactionDescription.trim().toUpperCase();
        }
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        if (category == null) {
            System.out.println("Category Cannot Be Empty");
        }

        this.category = category;

        //Switch case to apply correct value to the enums (Might be a redundant considering the code in Category enum
        // not sure right now)
        switch(category) {
            case TUITION ->  this.category = Category.valueOf("TUITION");
            case TEXTBOOKS ->  this.category = Category.valueOf("TEXTBOOKS");
            case RENT ->  this.category = Category.valueOf("RENT");
            case UTILITIES ->  this.category = Category.valueOf("UTILITIES");
            case FOOD ->  this.category = Category.valueOf("FOOD");
            case TRANSPORT ->  this.category = Category.valueOf("TRANSPORT");
            case SCHOLARSHIP ->  this.category = Category.valueOf("SCHOLARSHIP");
            case PART_TIME_JOB ->  this.category = Category.valueOf("PART TIME JOB");
            case ALLOWANCE ->  this.category = Category.valueOf("ALLOWANCE");
            case OTHER ->  this.category = Category.valueOf("OTHER");
            case null -> {}
            default -> this.category = Category.NOT_PROVIDED;
        }
    }

    //Abstract class Methods(Inherited in Expenses and Income classes)
    //Methods should be overridden with reasonable logic in their required class
    public abstract String getTransactionType();

    public abstract double calculateEffectiveAmount(double amount);
}
