package budget;

//These imports are only used to check the date format when a date is typed in Main when the program runs
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

//Abstract class for transactions. Holds all the common attributes, validation and normalization
public abstract class Transaction {

    //Declaring attributes that are shared by every transaction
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
        return (transactionId != null && !transactionId.trim().isEmpty()) ? transactionId : "Transaction ID Not Known";
    }

    //Checks to make sure user input matches a specific format using .matches
    //In .matches(), ^ anchors the match to the start of the string
    //[A-Z], Matches any uppercase letter, {3}, makes sure it's always 3 letters/digits
    //- matches the hyphen, \\d matches digits (0-9) and $ anchors the end of the string
    public void setTransactionId(String transactionId) {
        if (transactionId == null || transactionId.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty.");
        }
        String trimmed = transactionId.trim().toUpperCase();
        if (!trimmed.matches("^[A-Z]{3}-\\d{3}$")) {
            throw new IllegalArgumentException("Invalid Transaction ID '" + trimmed + "'. Expected format: XXX-###.");
        }
        this.transactionId = trimmed;
    }

    //Returns the amount of the transaction
    public double getAmount() {
        return amount >= 0 ? amount : 0;
    }

    //Validates and sets the transaction amount
    public void setAmount(double amount) {
        if  (amount <= 0) {
            throw new  IllegalArgumentException("Amount must be positive.");
        }
        this.amount = amount;
    }

    //Returns the date of a transaction
    public String getDate() {
        return (date != null && !date.trim().isEmpty()) ? date : "N/A";
    }

    //Validates and sets the date
    public void setDate(String date) {
        if (date == null || date.trim().isEmpty()) {
            throw new  IllegalArgumentException("Date cannot be null or empty");
        }
        String trimmedDate = date.trim();
        try  {
            LocalDate.parse(trimmedDate);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid Date Format' " + trimmedDate + "'. Expected YYYY-MM-DD.", e);
        }
        this.date = trimmedDate;
    }

    //Returns the transaction description
    public String getTransactionDescription() {
        return (transactionDescription != null && !transactionDescription.trim().isEmpty()) ? transactionDescription :
                "No description";
    }

    //Validates and sets the transaction description
    public void setTransactionDescription(String transactionDescription) {
        if (transactionDescription == null || transactionDescription.trim().isEmpty()) {
            throw new  IllegalArgumentException("Transaction description cannot be null or empty");
        } else{
            this.transactionDescription = transactionDescription.trim().toUpperCase();
        }
    }

    //Returns the transaction category
    public Category getCategory() {
        return (category != null) ? category : Category.NOT_PROVIDED;
    }

    //Validates and assigns the transaction category
    public void setCategory(Category category) {
        if (category == null) {
            throw new  IllegalArgumentException("Category cannot be null");
        }
        this.category = category;
    }

    //Builds a summary of the transaction details
    //Subclasses create their versions of this method to add details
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
