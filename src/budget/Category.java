package budget;

//Represents the predefined categories that are available for selecting
//both Income and Expense transactions in the Project
public enum Category {

    //Expense Categories
    TUITION("TUITION"),
    TEXTBOOKS("TEXTBOOKS"),
    RENT("RENT"),
    UTILITIES("UTILITIES"),
    FOOD("FOOD"),
    TRANSPORT("TRANSPORT"),

    //Income Categories
    SCHOLARSHIP("SCHOLARSHIP"),
    PART_TIME_JOB("PART TIME JOB"),
    ALLOWANCE("ALLOWANCE"),

    //Defaults
    OTHER("OTHER"),
    NOT_PROVIDED("NOT PROVIDED");

    //Display label that's associated with each constant
    private final String categoryString;

    //Constructor for a constant with it's formatted display name
    Category(String categoryString) {
        this.categoryString = categoryString;
    }

    //Returns the display label for this category
    public String getCategoryString() {
        return categoryString;
    }
}
