public class Card {
    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";

    private int value;
    private final String color;
    private String sign; // "+" or "-" (empty for special cards)
    private final String type; // "normal", "flip" or "double"

    public Card(int value, String color, String sign, String type) {
        this.value = value;
        this.color = color;
        this.sign = sign;
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public int getValue() {
        return value;
    }

    public String getColor() {
        return color;
    }

    public String getSign() {
        return sign;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public boolean isSpecial() {
        return !type.equals("normal");
    }

    // Contribution of this card to a board total (special cards add nothing themselves).
    public int signedValue() {
        if (isSpecial()) {
            return 0;
        }
        return sign.equals("-") ? -value : value;
    }

    @Override
    public String toString() {
        if (type.equals("flip")) {
            return "+/-";
        } else if (type.equals("double")) {
            return "x2";
        }
        String text = sign + value;
        switch (color) {
            case "yellow": return YELLOW + text + RESET;
            case "green":  return GREEN + text + RESET;
            case "red":    return RED + text + RESET;
            case "blue":   return BLUE + text + RESET;
            default:       return text;
        }
    }
}
