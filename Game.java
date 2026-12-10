import java.util.Date;

public class Game {
    private static final int HAND_SIZE = 4;       // every side holds exactly 4 hand cards
    private static final int POOL_SIZE = 10;      // 4 of these 10 random cards become the hand
    private static final int SPECIAL_SLOTS = 2;   // slots in the pool that may become flip/double
    private static final double SPECIAL_CHANCE = 0.2;
    private static final int MAX_BOARD = 9;
    private static final int TARGET = 20;
    private static final int WIN_SCORE = 3;
    private static final String[] COLORS = {"blue", "yellow", "red", "green"};

    // One participant (player or computer): hand cards + board cards.
    private static class Side {
        Card[] hand = new Card[HAND_SIZE];
        Card[] board = new Card[MAX_BOARD];
        int boardSize = 0;

        int value() {
            int sum = 0;
            for (int i = 0; i < boardSize; i++) sum += board[i].signedValue();
            return sum;
        }

        boolean allBlue() {
            if (boardSize == 0) return false;
            for (int i = 0; i < boardSize; i++) {
                if (!board[i].isSpecial() && !board[i].getColor().equals("blue")) return false;
            }
            return true;
        }

        // Last normal (non-special) card on the board: the target of flip / double.
        Card lastNormalCard() {
            for (int i = boardSize - 1; i >= 0; i--) {
                if (!board[i].isSpecial()) return board[i];
            }
            return null;
        }

        void clearBoard() {
            for (int i = 0; i < MAX_BOARD; i++) board[i] = null;
            boardSize = 0;
        }
    }

    private Deck gameDeck;
    private final Side player = new Side();
    private final Side computer = new Side();
    private int playerScore = 0;
    private int computerScore = 0;
    private boolean isOver = false;
    private boolean computerStanding = false;

    public Game() {
        newDeck();
        player.hand = generateHand();
        computer.hand = generateHand();
    }

    private void newDeck() {
        gameDeck = new Deck();
        gameDeck.shuffle();
    }

    // ---------- hand generation ----------

    private Card[] generateHand() {
        Card[] pool = new Card[POOL_SIZE];
        for (int i = 0; i < POOL_SIZE - SPECIAL_SLOTS; i++) {
            pool[i] = randomSignedCard();
        }
        for (int i = POOL_SIZE - SPECIAL_SLOTS; i < POOL_SIZE; i++) {
            pool[i] = Math.random() < SPECIAL_CHANCE ? randomSpecialCard() : randomSignedCard();
        }
        // shuffle the pool, then take the first 4 -> 4 distinct random cards
        for (int i = POOL_SIZE - 1; i > 0; i--) {
            int j = (int) (Math.random() * (i + 1));
            Card temp = pool[i];
            pool[i] = pool[j];
            pool[j] = temp;
        }
        Card[] hand = new Card[HAND_SIZE];
        for (int i = 0; i < HAND_SIZE; i++) hand[i] = pool[i];
        return hand;
    }

    private Card randomSignedCard() {
        int value = (int) (Math.random() * 6) + 1; // 1..6
        String color = COLORS[(int) (Math.random() * COLORS.length)];
        String sign = Math.random() < 0.5 ? "+" : "-";
        return new Card(value, color, sign, "normal");
    }

    private Card randomSpecialCard() {
        String type = Math.random() < 0.5 ? "flip" : "double";
        return new Card(0, "", "", type);
    }

    // ---------- actions (shared by player and computer) ----------

    private Card draw(Side side) {
        if (side.boardSize >= MAX_BOARD) return null;
        Card card = gameDeck.dealTopCard();
        if (card == null) { // cannot normally happen, but never crash on an empty deck
            newDeck();
            card = gameDeck.dealTopCard();
        }
        side.board[side.boardSize++] = card;
        return card;
    }

    // Returns null if the card was played, otherwise the reason why it could not be played.
    private String playCard(Side side, int index) {
        if (index < 0 || index >= HAND_SIZE) return "Invalid card number.";
        Card card = side.hand[index];
        if (card == null) return "You have already played that card.";
        if (side.boardSize >= MAX_BOARD) return "Your board is full.";
        if (card.isSpecial()) {
            Card target = side.lastNormalCard();
            if (target == null) return "There is no card on the board to use it on.";
            if (card.getType().equals("flip")) {
                target.setSign(target.getSign().equals("-") ? "+" : "-");
            } else {
                target.setValue(target.getValue() * 2);
            }
        }
        side.hand[index] = null;
        side.board[side.boardSize++] = card;
        return null;
    }

    public Card hitPlayer() {
        return draw(player);
    }

    public String playCardPlayer(int index) {
        return playCard(player, index);
    }

    // ---------- computer ----------

    // One computer action (play a card or draw). Returns false once the computer stands.
    public boolean computerStep() {
        if (computerStanding) return false;
        int value = computer.value();
        if (value == TARGET) { computerStanding = true; return false; }

        // 1) reach exactly 20 with a hand card
        int exact = findPlay(value, TARGET, TARGET);
        if (exact >= 0) {
            announcePlay(exact);
            return true;
        }
        if (value > TARGET) {
            // 2) busted: try to come back to <= 20 with the best fixing card
            int fix = findPlay(value, Integer.MIN_VALUE, TARGET);
            if (fix >= 0) {
                announcePlay(fix);
                return true;
            }
        } else if (value <= 15) {
            // 3) low total: draw
            Card card = draw(computer);
            if (card != null) {
                System.out.println("Computer drew a card: " + card);
                return true;
            }
        }
        computerStanding = true; // 16..20, cannot recover, or board full
        return false;
    }

    // Called when the player stands: the computer finishes its turn.
    public void computersTurn() {
        for (int guard = 0; guard < 40 && computerStep(); guard++) {
            // keep acting until the computer stands
        }
        computerStanding = true;
    }

    // Best hand card (index) whose result lands in [min, max] and is closest to 20, or -1.
    private int findPlay(int value, int min, int max) {
        int bestIndex = -1;
        int bestResult = Integer.MIN_VALUE;
        Card target = computer.lastNormalCard();
        for (int i = 0; i < HAND_SIZE; i++) {
            Card card = computer.hand[i];
            if (card == null || computer.boardSize >= MAX_BOARD) continue;
            int result;
            if (card.getType().equals("normal")) {
                result = value + card.signedValue();
            } else if (target == null) {
                continue;
            } else if (card.getType().equals("flip")) {
                result = value - 2 * target.signedValue();
            } else {
                result = value + target.signedValue(); // double adds the target once more
            }
            if (result >= min && result <= max && result != value && result > bestResult) {
                bestResult = result;
                bestIndex = i;
            }
        }
        return bestIndex;
    }

    private void announcePlay(int index) {
        Card card = computer.hand[index];
        playCard(computer, index);
        System.out.println("Computer played the card: " + card);
    }

    // ---------- round evaluation ----------

    // Called when both sides stand. Returns the message to show and prepares the next round.
    public String evaluateResults() {
        int p = player.value();
        int c = computer.value();
        boolean playerBlue = p == TARGET && player.allBlue();
        boolean computerBlue = c == TARGET && computer.allBlue();
        String message;

        if (playerBlue && !computerBlue) {
            playerScore = WIN_SCORE;
            message = "Player has exactly 20 with only blue cards and wins the game!";
        } else if (computerBlue && !playerBlue) {
            computerScore = WIN_SCORE;
            message = "Computer has exactly 20 with only blue cards and wins the game!";
        } else if (p > TARGET && c > TARGET) {
            message = "Both players busted. It is a tie.";
        } else if (p > TARGET) {
            computerScore++;
            message = "Player busted. Computer won this turn.";
        } else if (c > TARGET) {
            playerScore++;
            message = "Computer busted. Player won this turn.";
        } else if (p > c) {
            playerScore++;
            message = "Player won this turn.";
        } else if (c > p) {
            computerScore++;
            message = "Computer won this turn.";
        } else {
            message = "It is a tie.";
        }

        if (playerScore >= WIN_SCORE || computerScore >= WIN_SCORE) {
            isOver = true;
        }
        resetRound();
        return message;
    }

    // After a round the boards are cleared and the deck is rebuilt; unused hand cards stay.
    private void resetRound() {
        player.clearBoard();
        computer.clearBoard();
        computerStanding = false;
        newDeck();
    }

    public void displayScores() {
        System.out.println("Player Score: " + playerScore);
        System.out.println("Computer Score: " + computerScore);
    }

    public Turn turnResult() {
        return new Turn(new Date(), computerScore, playerScore);
    }

    // ---------- getters ----------

    public int getPlayerBoardValue() { return player.value(); }
    public int getComputerBoardValue() { return computer.value(); }
    public Card[] getPlayerHand() { return player.hand; }
    public Card[] getComputerHand() { return computer.hand; }
    public Card[] getPlayerBoard() { return player.board; }
    public Card[] getComputerBoard() { return computer.board; }
    public int getPlayerHandSize() { return HAND_SIZE; }
    public int getComputerHandSize() { return HAND_SIZE; }
    public int getPlayerBoardSize() { return player.boardSize; }
    public int getComputerBoardSize() { return computer.boardSize; }
    public int getPlayerScore() { return playerScore; }
    public int getComputerScore() { return computerScore; }
    public boolean getGameState() { return isOver; }
}