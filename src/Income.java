package src;

public class Income extends Transaction {

    private String source;

    // +Income()
    public Income() {
        super();
        this.source = "NO SOURCE";
    }

    public Income(String id, double amount, String date, String description,
                  Category category, String source) {
        super(id, amount, date, description, category); 
        setSource(source);
    }

    public String getSource() {
        return source;
    }

    // setSource(String source) : void
    public void setSource(String source) {
        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException("Source cannot be empty.");
        }
        this.source = source.trim();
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