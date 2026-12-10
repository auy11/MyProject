import java.util.Date;

public class Turn {
    private final Date date;
    private final int computerScore;
    private final int playerScore;

    public Turn(Date date, int computerScore, int playerScore) {
        this.date = date;
        this.computerScore = computerScore;
        this.playerScore = playerScore;
    }

    public Date getDate() {
        return date;
    }

    public int getComputerScore() {
        return computerScore;
    }

    public int getPlayerScore() {
        return playerScore;
    }
}
