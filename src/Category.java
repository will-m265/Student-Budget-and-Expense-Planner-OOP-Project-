package src;

public enum Category {

    TUITION("TUITION"),
    TEXTBOOKS("TEXTBOOKS"),
    RENT("RENT"),
    UTILITIES("UTILITIES"),
    FOOD("FOOD"),
    TRANSPORT("TRANSPORT"),
    SCHOLARSHIP("SCHOLARSHIP"),
    PART_TIME_JOB("PART TIME JOB"),
    ALLOWANCE("ALLOWANCE"),
    OTHER("OTHER"),
    NOT_PROVIDED("NOT PROVIDED");

    public final String categoryString;

    Category(String categoryString) {
        this.categoryString = categoryString;
    }

    public String getCategoryString() {
        return this.categoryString;
    }
}
