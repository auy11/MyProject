import java.util.Scanner;

public class Main {
    private static final String HISTORY_FILE = "game_history.txt";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        History history = new History();
        history.load(HISTORY_FILE);
        boolean end = false;

        while (!end) {
            System.out.println();
            System.out.println("1: To start a new game, type 'start'");
            System.out.println("2: To display the game history, type 'history'");
            System.out.println("3: To end the program, type 'end'");
            String input = readLine(scanner);
            if (input == null) break; // input stream closed

            if (input.equals("start")) {
                playGame(scanner, history);
            } else if (input.equals("history")) {
                history.showHistory();
            } else if (input.equals("end")) {
                end = true;
            } else {
                System.out.println("Invalid action");
            }
        }
        scanner.close();
    }

    // Plays one full game (first to 3 round wins). Returns false if the input stream closed.
    private static boolean playGame(Scanner scanner, History history) {
        Game game = new Game();
        System.out.println("New game started. The first side to win 3 rounds wins the game.");

        while (!game.getGameState()) {
            boolean standing = false;
            while (!standing) {
                createGameTable(game);
                System.out.println("\nChoose an action: 'hit' or 'stand', or type a card number (1-4) to play that card");
                String action = readLine(scanner);
                if (action == null) return false; // abandon the game, nothing is recorded

                if (action.equals("hit")) {
                    Card card = game.hitPlayer();
                    if (card == null) {
                        System.out.println("Your board is full, cannot hit anymore.");
                    } else {
                        System.out.println("You drew: " + card);
                        game.computerStep();
                    }
                } else if (action.equals("stand")) {
                    standing = true;
                } else if (action.matches("[1-4]")) {
                    String error = game.playCardPlayer(Integer.parseInt(action) - 1);
                    if (error != null) System.out.println(error);
                    else game.computerStep();
                } else {
                    System.out.println("Invalid action");
                }

                if (!standing && game.getPlayerBoardValue() == 20) {
                    System.out.println("You reached 20, you stand automatically.");
                    standing = true;
                }
            }

            game.computersTurn();
            createGameTable(game);
            System.out.println(game.evaluateResults());
            game.displayScores();
        }

        System.out.println(game.getPlayerScore() > game.getComputerScore()
                ? "\nYou won the game!" : "\nThe computer won the game!");
        history.addTurn(game.turnResult());
        history.save(HISTORY_FILE);
        return true;
    }

    // Returns the trimmed, lower-cased line or null if there is no more input.
    private static String readLine(Scanner scanner) {
        if (!scanner.hasNextLine()) return null;
        return scanner.nextLine().trim().toLowerCase();
    }

    // DISPLAY FUNCTIONS

    private static void displayPlayerHand(Game game) {
        System.out.print("Your hand: ");
        Card[] hand = game.getPlayerHand();
        for (int i = 0; i < game.getPlayerHandSize(); i++) {
            System.out.print((i + 1) + ":" + (hand[i] == null ? "(played)" : hand[i]));
            if (i != game.getPlayerHandSize() - 1) System.out.print(" ");
        }
        System.out.println();
    }

    private static void displayPlayerBoard(Game game) {
        System.out.print("Your board: ");
        printBoard(game.getPlayerBoard(), game.getPlayerBoardSize());
        System.out.println("Total Value in the Player's Board: " + game.getPlayerBoardValue());
    }

    private static void displayComputerHand(Game game) {
        System.out.print("Computer hand: ");
        Card[] hand = game.getComputerHand();
        for (int i = 0; i < game.getComputerHandSize(); i++) {
            System.out.print(hand[i] == null ? "O" : "X"); // X = unplayed (hidden), O = played
            if (i != game.getComputerHandSize() - 1) System.out.print(" ");
        }
        System.out.println();
    }

    private static void displayComputerBoard(Game game) {
        System.out.print("Computer board: ");
        printBoard(game.getComputerBoard(), game.getComputerBoardSize());
        System.out.println("Total Value in the Computer's Board: " + game.getComputerBoardValue());
    }

    private static void printBoard(Card[] board, int size) {
        if (size == 0) {
            System.out.println("Empty!");
            return;
        }
        for (int i = 0; i < size; i++) {
            System.out.print(board[i]);
            if (i != size - 1) System.out.print(" ");
        }
        System.out.println();
    }

    private static void createGameTable(Game game) {
        System.out.println();
        displayComputerHand(game);
        displayComputerBoard(game);
        System.out.println();
        displayPlayerHand(game);
        displayPlayerBoard(game);
    }
}