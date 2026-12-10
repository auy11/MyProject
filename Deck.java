public class Deck {
    private static final String[] COLORS = {"blue", "yellow", "red", "green"};
    private Card[] cards;
    private int size;

    public Deck() {
        cards = new Card[40]; // 10 cards for each of the 4 colors
        size = 0;
        initializeDeck();
    }

    private void initializeDeck() {
        for (String color : COLORS) {
            for (int i = 1; i <= 10; i++) {
                cards[size++] = new Card(i, color, "+", "normal");
            }
        }
    }

    // Fisher-Yates shuffle over the cards that are still in the deck.
    public void shuffle() {
        for (int i = size - 1; i > 0; i--) {
            int j = (int) (Math.random() * (i + 1));
            Card temp = cards[i];
            cards[i] = cards[j];
            cards[j] = temp;
        }
    }

    public Card dealTopCard() {
        if (size == 0) return null;
        Card card = cards[--size];
        cards[size] = null;
        return card;
    }

    public Card dealBottomCard() {
        if (size == 0) return null;
        Card card = cards[0];
        for (int i = 1; i < size; i++) {
            cards[i - 1] = cards[i];
        }
        cards[--size] = null;
        return card;
    }

    public int getLength() {
        return size;
    }
}
