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
 

Random r = new Random();
public class Card{
      private int value;
      private String colors;// blue , yellow ,  red , green , white. 
      private String degree;// negative , positive ,  double , flip , blank.
 Card(String colors, String degree , int value){
      this.value=value;
      this.degree=degree;
      this.colors=colors;
 }
}

 public int getValue{
      return value;
 }

 public String getColors{
       return colors;
 }

 public String getDegree;{
       return degree;
}
         
public void setMyboard(int a , Card card){
        this.myboard[a] = card;
} 
public void setComboard(int a, Card card){
       this.comboard[a] = card;
}

public Bluejack(){
     myboard=new Card[9];//We have max 9 cards in game.
     comboard = new Card[9];//We have max 9 cards in game.
     game();

}

public void game(){
     setcards();
     shuffle();
     sethand();
     returns();
     


}
public void setcards() {
    this.cards=new Card[4][10];
    String[] colors = {"Blue","Yellow","Green","Red","White"};
    String[] degree = {"Positive","Negative","Double","Flip","Blank"};

for(int i = 0; i<4;i++){
    for(int m = 0; m<10;m++){
         cards[i][m] =  new Card(colors[i],"Blank",m+1);
    }
 }
}
public void shuffle() {
    for(int i = 0; i<4; i++){
         for(int m = 0; m<10; m++){
            int randindex = r.nextInt(4);
            int randindex2 = r.nextInt(10);
            Card temp = cards[randindex][randindex2];
            cards[randindex][randindex2] = cards[i][m];
            cards[i][m] = temp;
         }
    }

}

}



      