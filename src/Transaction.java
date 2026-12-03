package src;


import java.time.LocalDate;
import java.time.format.DateTimeParseException;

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
        this();
        setTransactionId(transactionId);
        setAmount(amount);
        setDate(date);
        setTransactionDescription(transactionDescription);
        setCategory(category);
    }

    //Getters and Setters for the transaction class
    public String getTransactionId() {
        return (transactionId != null && !transactionId.trim().isEmpty()) ? transactionId : "TXN-000";
    }

    public void setTransactionId(String transactionId) {
        if (transactionId == null || transactionId.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty.");
        }
        String trimmed = transactionId.trim();
        if (!trimmed.matches("^[A-Z]{3}-\\d{3}$")) {
            throw new IllegalArgumentException("Invalid Transaction ID '" + trimmed + "'. Expected format: XXX-###.");
        }
        this.transactionId = trimmed;
    }

    public double getAmount() {
        return amount >= 0 ? amount : 0;
    }

    public void setAmount(double amount) {
        if  (amount <= 0) {
            throw new  IllegalArgumentException("Amount must be positive");
        }
        this.amount = amount;
    }

    public String getDate() {
        return (date != null && !date.trim().isEmpty()) ? date : "N/A";
    }

    public void setDate(String date) {
        if (date == null || date.isEmpty()) {
            throw new  IllegalArgumentException("Date cannot be null or empty");
        }
        String trimmedDate = date.trim().toUpperCase();
        try  {
            LocalDate localDate = LocalDate.parse(trimmedDate);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid Date Format ' " + trimmedDate + "'. Expected YYYY-MM-DD.", e);
        }
        this.date = date;
    }

    public String getTransactionDescription() {
        return (transactionDescription != null && !transactionDescription.trim().isEmpty()) ? transactionDescription :
                "No description";
    }

    public void setTransactionDescription(String transactionDescription) {
        if (transactionDescription == null || transactionDescription.isEmpty()) {
            throw new  IllegalArgumentException("Transaction description cannot be null or empty");
        } else{
            this.transactionDescription = transactionDescription.trim().toUpperCase();
        }
    }

    public Category getCategory() {
        return (category != null) ? category : Category.NOT_PROVIDED;
    }

    public void setCategory(Category category) {
        if (category == null) {
            throw new  IllegalArgumentException("Category cannot be null");
        }
        this.category = category;
    }

    public String getSummary() {
        return String.format("[%s] %s | GHS %.2f | %s | %s | %s",
                getTransactionId(), getTransactionType(), getAmount(), getDate(),
                getCategory().getCategoryString(), getTransactionDescription());
    }

    //Abstract class Methods(Inherited in Expenses and Income classes)
    //Methods should be overridden with reasonable logic in their required class
    public abstract String getTransactionType();

    public abstract double calculateEffectiveAmount();
}
