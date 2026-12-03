package src;

public class Income extends Transaction {
    private String source;
    private boolean recorded;

    // +Income()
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

    public String getSource() {
        return (source != null && !source.trim().isEmpty()) ? source : "Unknown";
    }

    // setSource(String source) : void
    public void setSource(String source) {
        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException("Source cannot be empty.");
        }
        this.source = source.trim();
    }

    public boolean recordIncome() {
        if (recorded){
            return false;
        }
        Expense.addIncome(this);
        recorded = true;
        return true;
    }

    @Override
    public void setTransactionId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty.");
        }
        String trimmed = id.trim();
        if (!trimmed.matches("^INC-\\d{3}$")) {
            throw new IllegalArgumentException(
                    "Invalid Income ID '" + trimmed + "'. Expected format: INC-### (e.g., INC-101).");
        }
        super.setTransactionId(trimmed);
    }

    @Override
    public String getSummary() {
        return super.getSummary() + " | Source: " + getSource();
    }

    // getTransactionType
    @Override
    public String getTransactionType() {
        return "Income";
    }

    // calculateEffectiveAmount
    @Override
    public double calculateEffectiveAmount() {
        return getAmount();
    }
}