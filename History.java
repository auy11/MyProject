import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class History {
    private static final int MAX_GAMES = 10;
    private final Turn[] turns = new Turn[MAX_GAMES]; // oldest first
    private int count = 0;

    public void addTurn(Turn turn) {
        if (count < MAX_GAMES) {
            turns[count++] = turn;
        } else { // history is full: drop the oldest game
            for (int i = 0; i < MAX_GAMES - 1; i++) {
                turns[i] = turns[i + 1];
            }
            turns[MAX_GAMES - 1] = turn;
        }
    }

    public int getLength() {
        return count;
    }

    public Turn getTurn(int index) {
        return turns[index];
    }

    // Newest game first.
    public void showHistory() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (int i = 0; i < MAX_GAMES; i++) {
            int index = count - 1 - i;
            if (index < 0) {
                System.out.println((i + 1) + ": Game not played yet.");
            } else {
                Turn t = turns[index];
                System.out.println((i + 1) + ": Player: " + t.getPlayerScore() + " - Computer: "
                        + t.getComputerScore() + ", " + format.format(t.getDate()));
            }
        }
    }

    // File format: one game per line -> epochMillis;playerScore;computerScore
    public void save(String path) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            for (int i = 0; i < count; i++) {
                writer.println(turns[i].getDate().getTime() + ";" + turns[i].getPlayerScore()
                        + ";" + turns[i].getComputerScore());
            }
        } catch (IOException e) {
            System.out.println("Could not save game history: " + e.getMessage());
        }
    }

    public void load(String path) {
        File file = new File(path);
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.trim().split(";");
                if (parts.length != 3) continue; // skip empty or old-format lines
                try {
                    addTurn(new Turn(new Date(Long.parseLong(parts[0])),
                            Integer.parseInt(parts[2]), Integer.parseInt(parts[1])));
                } catch (NumberFormatException ignored) {
                    // skip a corrupted line instead of crashing
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read game history: " + e.getMessage());
        }
    }
}
