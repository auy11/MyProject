
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;
import java.util.Scanner;

public class bluejack {
    // Static kullanmamın sebebi önce onları boş olarak gösterip sonra istediğim değerleri atamak.
    //Değişmeyecek değerler için final kullandım.

    private static final double FLIP_X2_PROBABILITY = 0.04;//iki destede toplam 2 özel kartın gelme olasılığı.
    private static final double FLIP_PROBABILITY = 0.2;//iki destedeki flipcard gelme olasılığı.
    private static final double X2_PROBABILITY = 0.2;//iki destedeki  doublecard gelme olasılığı.
 
    private static final int Game_Deck = 40;// Toplam kart sayısı.
    private static final int CARDS_PER_COLOR = 10;
    private static final  int MAX_CARDS_IN_HAND = 8;
    private static final int WINNING_CARD_COUNT = 4;
    private static final int MAX_EXTRA_CARDS = 3;
    private static final int MAX_GAME_HISTORY = 10;//Kaç oyunun tutulacağını gösteriyor.
    private static final int MAX_BOARD_SIZE = 9;// En fazla 9 kart olacağını belirtmek için kullanılır.
    private static final String[] COLORS = {"Red", "Blue", "Green", "Yellow"};
    private static final Random random = new Random();
    private static final Scanner sc = new Scanner(System.in);

    

    private static int playerWins=0;
    private static int computerWins=0;
    private static int[][] GameHistory=new int[MAX_GAME_HISTORY][2];//10 oyun sonundaki durumu göstermek için max game history, 2 de player ve computer için.
    private static int gameIndex=0;
    
    public static void main(String[]  args){
           try{
            playGame();
           }catch(Exception e){
               System.out.println("Error:" + e.getMessage());
           }finally{
              sc.close();
           }
               
           }
           private static void shuffleDeck(int[][] deck) {
            int n = deck.length;
            Random random = new Random();
    
            for (int i = n - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);
    
                // Swap deck[i] with deck[j]
                int[] temp = deck[i];
                deck[i] = deck[j];
                deck[j] = temp;
            }
        }
        private static int[][] dealInitialCards() {
            int[][] deck = new int[Game_Deck][2];
    
        
            int index = 0;
            for (int colorIndex = 0; colorIndex < COLORS.length; colorIndex++) {
                for (int cardValue = 1; cardValue <= CARDS_PER_COLOR; cardValue++) {
                    deck[index++] = new int[]{colorIndex, cardValue};
                }
            }
    
            // Shuffle the deck
            shuffleDeck(deck);
    
            // Deal the initial cards
            int[][] hand = new int[MAX_CARDS_IN_HAND][2];
            boolean[] colorsUsed = new boolean[COLORS.length];
    
            for (int i = 0; i < WINNING_CARD_COUNT; i++) {
                int[] card = deck[i];
                hand[i] = card;
                colorsUsed[card[0]] = true;
            }
            SpecialCard(hand);
    
            return hand;
        }
    private static void displayHands(int[][] computerHand, int[][] playerHand) {
        System.out.println("Computer Hand: " + arrayToString(computerHand));
        System.out.println("Player Hand: " + arrayToString(playerHand));

    }
    private static void SpecialCard(int[][] hand) {
        if (hand.length > WINNING_CARD_COUNT) {
            double rand = random.nextDouble();
          if (rand < FLIP_X2_PROBABILITY) {
                int[] flipCard = {4, -1};
                hand[WINNING_CARD_COUNT - 1] = flipCard;
          }else if (rand < FLIP_X2_PROBABILITY + FLIP_PROBABILITY) { //Olasılık hesabı kısmı.
                int[] doubleCard = dealCard();
                hand[WINNING_CARD_COUNT - 1] = doubleCard;
          } else if (rand < FLIP_X2_PROBABILITY + FLIP_PROBABILITY + X2_PROBABILITY) {
                int[] flipCard = {4, 2};
                hand[WINNING_CARD_COUNT - 1] = flipCard;
            }
        }
    }
    private static int[] dealCard() {
        int colorIndex = random.nextInt(COLORS.length);
        int cardValue = random.nextInt(CARDS_PER_COLOR) + 1;
        return new int[]{colorIndex, cardValue};
    }
    private static int[][] modifyHand(int[][] hand, int[] card) { // Eldeki kartları değiştirme methodu.
        for (int i = 0; i < hand.length; i++) {
            if (hand[i][0] == 0) {
                hand[i] = card;
                break;
            }
        }
        return hand;
    
    }
    private static void playGame() throws Exception {//Oyun oynanırken hata vermemesi için kullandım.
        while (true) {
            long startTime = System.currentTimeMillis();//Oyunun süresini belirlemek için kullandım.
 
            int[][] playerHand = dealInitialCards();
            int[][] computerHand = dealInitialCards();
            int extraCardCount = 0;

            while (true) {
                displayHands(computerHand, playerHand);
                char choice = getPlayerChoice(extraCardCount);
 
                if (choice == 'h') {  //Hit seçeneği için  kullandım.
                    int[] card = dealCard();
                    playerHand = modifyHand(playerHand, card);
                    System.out.println("Player drew a card: " + cardToString(card));//Kartı integerdan değerini string olarak yazdırma.
                    extraCardCount++;//Ekstra olan 4 kartı birer birer artırmak için kullandım.

                   if (extraCardCount >= MAX_EXTRA_CARDS || getTotal(playerHand) > 20) {
                        System.out.println("Maximum number of extra cards reached or player busted.");
                        break;
                    }
                } else if (choice == 's') { //Stand seçeneği için  kullandım.
                    break;
                 } else {
                    throw new Exception("Invalid choice. Please enter 'h' to hit or 's' to stand.");
                }

                int[] computerCard = dealCard();
                computerHand = modifyHand(computerHand, computerCard);
                System.out.println("Computer drew a card: " + cardToString(computerCard));
            }
            readGameHistoryFromFile();
            int[][] playerBoard = new int[2][MAX_BOARD_SIZE];
            int[][] computerBoard = new int[2][MAX_BOARD_SIZE];
 
            playerBoard = placeInitialCards(playerBoard, playerHand);//Kartları oyuncuya vermek için kullandım.
            computerBoard = placeInitialCards(computerBoard, computerHand);//Kartları bilgisayara vermek için kullandım.
            playBoardGame(playerBoard, computerBoard);
 
            displayResults(computerHand, playerHand, computerBoard, playerBoard);
 
            int playerScore = getTotal(playerHand) + getTotal(playerBoard);
            int computerScore = getTotal(computerHand) + getTotal(computerBoard);
         if (computerScore <= 20 && (computerScore >= playerScore || playerScore > 20)) {
                computerWins++;
                System.out.println("Computer wins this round!");
     } else {
                playerWins++;
                System.out.println("Player wins this round!");
            }
            recordGameResult();
            saveGameHistoryToFile();
 
            System.out.println("Player Wins: " + playerWins + " | Computer Wins: " + computerWins);
 
            if (playerWins == 3 || computerWins == 3) {
                endGame();
                break;
            }
            System.out.println("Do you want to play another round? (y/n): ");
            if (sc.nextLine().equalsIgnoreCase("n")) {
                endGame();
                break;
            }
 
            long endTime = System.currentTimeMillis();
            System.out.println("Round execution time: " + (endTime - startTime) + " milliseconds");
        }
    }
 
    private static void playBoardGame(int[][] playerBoard, int[][] computerBoard) {
        while (true) {
            displayBoards(computerBoard, playerBoard, getTotal(computerBoard), getTotal(playerBoard));
            char choice = getPlayerChoice();
 
            if (choice == 'p') {
                int[] card = dealCard();
                playerBoard = placeCard(playerBoard, card);
                System.out.println("Player placed a card: " + cardToString(card));
            } else if (choice == 'f') {
                break;
            } else {
                System.out.println("Invalid choice. Please enter 'p' to place a card or 'f' to finish your turn.");
            }
 
            int[] computerCard = dealCard();
            computerBoard = placeCard(computerBoard, computerCard);
            System.out.println("Computer placed a card: " + cardToString(computerCard));
        }
    }
    private static int[][] placeCard(int[][] board, int[] card) {
        for (int i = 0; i < MAX_BOARD_SIZE; i++) {
            if (board[0][i] == 0) {
                board[0][i] = card[0];
                board[1][i] = card[1];
                break;
            }
        }
        return board;
    }

        private static int[][] placeInitialCards(int[][] board, int[][] hand) {
            for (int i = 0; i < hand.length; i++) {
                board[0][i] = hand[i][0];
                board[1][i] = hand[i][1];
            }
            return board;
        }
     
        private static void endGame() {
            System.out.println("Game Over!");
            System.out.println("Game History:");
     
            for (int i = 0; i < gameIndex; i++) {
                System.out.println("Round " + (i + 1) + ": Player " + GameHistory[i][0] + " - Computer " + GameHistory[i][1]);
            }
        }
     
        private static void displayResults(int[][] computerHand, int[][] playerHand, int[][] computerBoard, int[][] playerBoard) {
            System.out.println("Computer Final Hand: " + arrayToString(computerHand) + " (Score: " + getTotal(computerHand) + ")");
            System.out.println("Player Final Hand: " + arrayToString(playerHand) + " (Score: " + getTotal(playerHand) + ")");
            System.out.println("Computer Board: " + boardToString(computerBoard) + " (Score: " + getTotal(computerBoard) + ")");
            System.out.println("Player Board: " + boardToString(playerBoard) + " (Score: " + getTotal(playerBoard) + ")");
        }
     
        private static char getPlayerChoice(int extraCardCount) {
            if (extraCardCount < MAX_EXTRA_CARDS) {
                System.out.print("Enter 'h' to hit or 's' to stand: ");
            } else {
                System.out.print("Enter 's' to stand: ");
            }
            return sc.nextLine().charAt(0);
        }
     
        private static char getPlayerChoice() {
            System.out.print("Enter 'p' to place a card or 'f' to finish your turn: ");
            return sc.nextLine().charAt(0);
        }
     
        private static void displayBoards(int[][] computerBoard, int[][] playerBoard, int computerScore, int playerScore) {
            System.out.println("Computer Board: " + boardToString(computerBoard) + " (Score: " + computerScore + ")");
            System.out.println("Player Board: " + boardToString(playerBoard) + " (Score: " + playerScore + ")");
        }
     
        private static int getTotal(int[][] hand) {
            int total = 0;
            for (int[] card : hand) {
                if (card[0] != 0) {
                    total += card[1];
                }
            }
            return total;
        }
     
        private static String cardToString(int[] card) {
            return COLORS[card[0]] + " " + (card[1] == -1 ? "Flip" : String.valueOf(card[1]));
        }
     
        private static String arrayToString(int[][] array) {
            StringBuilder sb = new StringBuilder();
            for (int[] card : array) {
                if (card[0] != 0) {
                    sb.append(cardToString(card)).append(", ");
                }
            }
            return sb.toString().replaceAll(", $", "");
        }
     
        private static String boardToString(int[][] board) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < MAX_BOARD_SIZE; i++) {
                if (board[0][i] != 0) {
                    sb.append(COLORS[board[0][i]]).append(" ").append(board[1][i]).append(", ");
                }
            }
            return sb.toString().replaceAll(", $", "");
        }
     
        private static void recordGameResult() {
            GameHistory[gameIndex % MAX_GAME_HISTORY][0] = playerWins;
            GameHistory[gameIndex % MAX_GAME_HISTORY][1] = computerWins;
            gameIndex++;

            String currentDate = getCurrentDate();
            System.out.println("Game recorded on: " + currentDate);
        }
        private static void saveGameHistoryToFile() {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter("game_history.txt"))) {
                for (int i = 0; i < gameIndex; i++) {
                    String line = "Round " + (i + 1) + ": Player " + GameHistory[i][0] + " - Computer " + GameHistory[i][1];
                    writer.write(line);
                    writer.newLine();
                }
            } catch (IOException e) {
                System.out.println("Error writing game history to file: " + e.getMessage());
            }
        }
        private static void readGameHistoryFromFile() {
            try (BufferedReader reader = new BufferedReader(new FileReader("game_history.txt"))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                }
            } catch (IOException e) {
                System.out.println("Error reading game history from file: " + e.getMessage());
            }        
        }
        private static String getCurrentDate() {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date date = new Date();
            return dateFormat.format(date);
        }
    }

    
    

            

        
            
        
        
         

            

           
    



    





    
