# Bluejack (SE115 project)

A console card game: get your board total as close to **20** as possible without going over.

## Build and run

```
javac *.java
java Main
```

Or as a jar (uses `Manifest.txt`):

```
javac *.java
jar cfm bluejack.jar Manifest.txt *.class
java -jar bluejack.jar
```

## Rules implemented

- Main deck: 40 cards (blue, yellow, red, green; values 1-10). `hit` draws the top card onto your board.
- Each side gets a **hand of 4 cards** (random signed cards `+1..+6` / `-1..-6`, with a small chance of a
  flip `+/-` or double `x2` card). The computer's hand is hidden (`X` = unplayed, `O` = played).
- Playing a hand card puts it on your board. `flip` changes the sign of your last board card, `double` doubles its value.
- A round ends when both sides stand. Closest to 20 without busting wins the round; busting loses (both bust = tie).
- Exactly 20 using only blue cards wins the whole game immediately.
- First side to win 3 rounds wins the game. The last 10 games are stored in `game_history.txt`.

## Classes

`Card`, `Deck`, `Game` (rules + computer AI), `History` / `Turn` (last 10 games, saved to file), `Main` (menu and display).

<img width="2272" height="4448" alt="auy11-myproject-diagram" src="https://github.com/user-attachments/assets/2af3cd64-393b-423e-8751-d125cb9c3bde" />

