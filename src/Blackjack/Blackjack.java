package Blackjack;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class Blackjack {
    private class Card {
        public static final int cardWidth = 150;
        public static final int cardHeight = 194;

        String value;
        String type;


        Card(String value, String type){
            this.value = value;
            this.type = type;
        }

        public String getCardName(){
            return this.toString();
        }

        public boolean isAce(){
            return this.value.equals("A");
        }

        @Override
        public String toString() {
            return this.value + "-" + this.type;
        }

        public int getValue() {
            return switch (this.value) {
                case "J", "Q", "K" -> 10;
                case "A" -> 11;
                default -> Integer.parseInt(this.value);
            };
        }

        public String getType() {
            return type;
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            Card card = (Card) o;
            return Objects.equals(this.value, card.value) && Objects.equals(this.type, card.type);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.value, this.type);
        }
    }

    private Deque<Card> deck;

    // dealer
    Card hiddenCard;
    List<Card> dealerHand = new ArrayList<>();
    int dealerSum = 0;
    int dealerAceCount = 0;

    // player
    List<Card> playerHand = new ArrayList<>();
    int playerSum = 0;
    int playerAceCount = 0;

    // window
    int boardWidth = 800;
    int boardHeight = boardWidth;
    JFrame frame = new JFrame("Black Jack");
    JPanel gamePanel = new JPanel() {
        @Override
        public void paintComponent(Graphics g){
            super.paintComponent(g);
            g.setFont(new Font("Arial", Font.PLAIN, 30));
            g.setColor(Color.white);

            // draw hidden card
            if (hiddenCard != null){
                g.drawImage(CardImages.CARDS.get("BACK"), 20,20,Card.cardWidth, Card.cardHeight, null);
            }
            for (int i = 0; i < dealerHand.size(); i++){
                Card current = dealerHand.get(i);
                int x = hiddenCard != null ? Card.cardWidth + 25 + (i * (Card.cardWidth + 5))
                        : 20 + (i * (Card.cardWidth + 5));
                g.drawImage(
                        CardImages.CARDS.get(current.getCardName()),
                        x,20,
                        Card.cardWidth,
                        Card.cardHeight,
                        null);
            }

            //draw player hand
            for (int i = 0; i < playerHand.size(); i++){
                Card current = playerHand.get(i);
                g.drawImage(
                        CardImages.CARDS.get(current.getCardName()),
                        20 + (i * (Card.cardWidth + 5)),500,
                        Card.cardWidth,
                        Card.cardHeight,
                        null);
            }

            // draw scores
            if (stayButton.isEnabled()){
                g.drawString("Dealer : " + (dealerSum - hiddenCard.getValue()), 20,340);
            } else {
                g.drawString("Dealer : " + dealerSum, 20,340);
            }
            g.drawString("Player : " + playerSum, 20,380);

            // Game finished
            if (!stayButton.isEnabled()){
                String message = evalWinner();
                g.drawString(message, 310,380);
            }
        }
    };
    JPanel buttonPanel = new JPanel();
    JButton hitButton = new JButton("Hit");
    JButton stayButton = new JButton("Stay");
    JButton resetButton = new JButton("Reset");

    public Blackjack(){
        startGame();
        frame.setVisible(true);
        frame.setSize(boardWidth, boardHeight);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        gamePanel.setLayout(new BorderLayout());
        gamePanel.setBackground(new Color(53,101,77));
        frame.add(gamePanel);

        hitButton.setFocusable(false);
        hitButton.addActionListener(event -> {
            pickNewCardFor("PLAYER");
            gamePanel.repaint();
        });
        buttonPanel.add(hitButton);

        stayButton.setFocusable(false);
        stayButton.addActionListener(event -> {
            hitButton.setEnabled(false);
            stayButton.setEnabled(false);
            getWinner();
            gamePanel.repaint();
        });
        buttonPanel.add(stayButton);

        resetButton.setFocusable(false);
        resetButton.addActionListener(event -> {
            resetGame();
            gamePanel.repaint();
        });
        buttonPanel.add(resetButton);
        frame.add(buttonPanel, BorderLayout.SOUTH);

    }

    public void startGame() {
        buildDeck();
        initDealerHand();
    }

    private void initDealerHand() {
        this.hiddenCard = this.deck.pop();
        this.dealerSum += this.hiddenCard.getValue();
        this.dealerAceCount += this.hiddenCard.isAce() ? 1 : 0;
        pickNewCardFor("DEALER");
    }

    private void initPlayerHand(){

    }

    private void pickNewCardFor(String type){
        if (type.equals("DEALER")){
            Card current = this.deck.pop();
            this.dealerSum += current.getValue();
            this.dealerAceCount += current.isAce() ? 1 : 0;
            this.dealerHand.add(current);
            reduceDealerAce();

//            System.out.println("DEALER : ");
//            System.out.println("Hidden card : " + hiddenCard);
//            System.out.println("Hand : " + dealerHand);
//            System.out.println("Dealer sum : " + dealerSum);
//            System.out.println("Dealer Ace count : " + dealerAceCount);
        }

        if (type.equals("PLAYER")){
            Card current = this.deck.pop();
            this.playerSum += current.getValue();
            this.playerAceCount += current.isAce() ? 1 : 0;
            this.playerHand.add(current);
            if (reducePlayerAce() > 21) hitButton.setEnabled(false);

//            System.out.println("PLAYER : ");
//            System.out.println("Hand : " + playerHand);
//            System.out.println("Player sum : " + playerSum);
//            System.out.println("Player Ace count : " + playerAceCount);

        }
    }

    private int reducePlayerAce() {
        while (playerSum > 21 && playerAceCount > 0){
            playerSum -= 10;
            playerAceCount --;
        }
        return playerSum;
    }

    private int reduceDealerAce() {
        while (dealerSum > 21 && dealerAceCount > 0){
            dealerSum -= 10;
            dealerAceCount --;
        }
        return dealerSum;
    }

    private void getWinner(){
        // finish dealer turn
        dealerHand.addFirst(hiddenCard);
        hiddenCard = null;
        while (dealerSum < 17){
            pickNewCardFor("DEALER");
        }
    }

    private String evalWinner(){
        if (playerSum > 21) return "DEALER WIN";
        else if (dealerSum > 21) return "PLAYER WIN";
        else if (playerSum > dealerSum) return "PLAYER WIN";
        else if (playerSum < dealerSum) return "DEALER WIN";
        else return "DRAW";
    }

    private void resetGame(){
        this.playerSum = 0;
        this.dealerSum = 0;
        this.dealerAceCount = 0;
        this.playerAceCount = 0;
        this.playerHand.clear();
        this.dealerHand.clear();
        this.stayButton.setEnabled(true);
        this.hitButton.setEnabled(true);
        this.startGame();
    }

    private void buildDeck() {
        this.deck = new ArrayDeque<>();
        List<Card> listCard = new ArrayList<>();

        String[] values = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
        String[] types = {"C", "D", "H", "S"};

        for (String typ : types){
            for (String val : values){
                listCard.add(new Card(val, typ));
            }
        }
        Collections.shuffle(listCard);
        this.deck.addAll(listCard);
    }
}
