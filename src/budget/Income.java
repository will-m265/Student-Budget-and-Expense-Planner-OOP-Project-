package budget;

//Represents an inflow of money into the student's wallet.
public class Income extends Transaction {
    //Field for income origin
    private String source;
    //Tracks whether this income has already been credited to the shared wallet to prevent double-counting.
    private boolean recorded;

    //Constructors
    public Income() {
        super();
        super.setTransactionId("INC-000");
        this.source = "UNKNOWN SOURCE";
        this.recorded = false;
    }

    public Income(String id, double amount, String date, String description,
                  Category category, String source) {
        super(id, amount, date, description, category); 
        this.source = "UNKNOWN SOURCE";
        this.recorded = false;
        setSource(source);
    }

    //Returns the source of this income, falling back to "Unknown Source" if unset.
    public String getSource() {
        return (source != null && !source.trim().isEmpty()) ? source : "UNKNOWN SOURCE";
    }

    //Validates and sets the income source.
    public void setSource(String source) {
        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException("Source cannot be empty.");
        }
        this.source = source.trim().toUpperCase();
    }

    //Credits this income's amount to the shared wallet tracked in Expense
    public boolean recordIncome() {
        if (recorded){
            return false;
        }
        Expense.addIncome(this);
        recorded = true;
        return true;
    }

    //Validates and sets the Income transaction ID, enforcing the {@code INC-###} pattern.
    @Override
    public void setTransactionId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty.");
        }
        String trimmed = id.trim().toUpperCase();
        if (!trimmed.matches("^INC-\\d{3}$")) {
            throw new IllegalArgumentException(
                    "Invalid Income ID '" + trimmed + "'. Expected format: INC-### (e.g., INC-101).");
        }
        super.setTransactionId(trimmed);
    }

    //Appends the income source to the base transaction summary.
    @Override
    public String getSummary() {
        return super.getSummary() + " | Source: " + getSource();
    }

    @Override
    public String getTransactionType() {
        return "Income";
    }

    @Override
    public double calculateEffectiveAmount() {
        return getAmount();
    }
}