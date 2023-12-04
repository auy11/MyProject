import java.util.Scanner;
import java.util.Random;

 class Bluejack{
    private Card[][] cards;//For all cards.
    private Card[] mydeck;//For my deck.
    private Card[] comdeck;//For computer's deck.
    private Card[] myhand;
    private Card[] comhand;//For computer's hand.
    private Card[] comboard;//For computer's board.
    private Card[] myboard;
 }

Random r = new Random();
public class Card{
      private int value;
      private String colors;// blue , yellow ,  red , green , white. 
      private String degree;// negative , positive ,  double , flip.
 Card(String colors, String degree , int value){
      this.value=value;
      this.degree=degree;
      this.colors=colors;
 }

 public int getValue{
      return value;
 }

 public String getColors{
       return colors;
 }

 public String getDegree{
       return degree;
 }

 }
public Card[][] getCards() {
    return cards;
}
public void setCards(Card[][] cards) {
    this.cards = cards;
}
public Card[] getMydeck() {
    return mydeck;
}
public void setMydeck(Card[] mydeck) {
    this.mydeck = mydeck;
}
public Card[] getComdeck() {
    return comdeck;
}
public void setComdeck(Card[] comdeck) {
    this.comdeck = comdeck;
}
public Card[] getMyhand() {
    return myhand;
}
public void setMyhand(Card[] myhand) {
    this.myhand = myhand;
}
public Card[] getComhand() {
    return comhand;
}
public void setComhand(Card[] comhand) {
    this.comhand = comhand;
}
public Card[] getComboard() {
    return comboard;
}
public void setComboard(Card[] comboard) {
    this.comboard = comboard;
}
public Card[] getMyboard() {
    return myboard;
}
public void setMyboard(Card[] myboard) {
    this.myboard = myboard;
}
public Random getR() {
    return r;
}
public void setR(Random r) {
    this.r = r;
}
         



      