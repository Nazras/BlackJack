import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.Border;


public class BlackJack {
    private class Card{
        String value;
        String type;

        Card(String value, String type){
            this.value = value;
            this.type = type;
        }

        public String toString(){
            return value +"-" + type;
        }

        public int getValue(){
            if("AJQK".contains(value)){ // A J Q K
                if(value == "A"){
                    return 11;
                }
                return 10;
            }
            return Integer.parseInt(value); //2-10
        }

        public boolean isAce(){
            return value == "A";
        }

        public String getImagePath(){
            return "./cards/" + toString() + ".png";
        }
    }

    ArrayList<Card> deck;
    Random random = new Random(); //shuffle the deck
    
    //dealer
    Card hiddenCard;
    ArrayList<Card> dealerHand;
    int dealerSum;
    int dealerAceCount;

    //player
    ArrayList<Card> playerHand;
    int playerSum;
    int playerAceCount;
    
    //window
    int boardWidth = 600;
    int boarderHeight = boardWidth;
    int cardWidth = 110; //ratio 1/1.4
    int cardHeight = 154;

    JFrame frame = new JFrame ("Black Jack");
    JPanel gamepanel = new JPanel() {
        @Override
        public void paintComponent(Graphics g){
            super.paintComponent(g);
            
            try{
                //draw hidden card
                Image hiddenCardImg = new ImageIcon(getClass().getResource("./cards/BACK.png")).getImage();
                if (!staybutton.isEnabled()){
                    hiddenCardImg = new ImageIcon(getClass().getResource(hiddenCard.getImagePath())).getImage();
                }
                g.drawImage(hiddenCardImg, 20, 20, cardWidth, cardHeight, null);

                //draw dealer's hand
                for(int i = 0; i<dealerHand.size(); i++){
                    Card card = dealerHand.get(i);
                    Image cardImg = new ImageIcon(getClass().getResource(card.getImagePath())).getImage();
                    g.drawImage(cardImg, cardWidth +25 + (cardWidth + 5)*i, 20, cardWidth, cardHeight, null);
                }

                //draw player's hand
                for(int i=0; i<playerHand.size(); i++){
                    Card card = playerHand.get(i);
                    Image cardImg = new ImageIcon(getClass().getResource(card.getImagePath())).getImage();
                    g.drawImage(cardImg, 20 + (cardWidth + 5)*i, 320, cardWidth, cardHeight, null);
                }

                if(!staybutton.isEnabled()){
                    dealerSum = reduceDealerAce();
                    playerSum = reducePlayerAce();
                    System.out.println("STAY: ");
                    System.out.println(dealerSum);
                    System.out.println(playerSum);

                    String message = "";
                    if (playerSum > 21){
                        message = "You Lose!";
                    }
                    else if (dealerSum > 21){
                        message = "You Win!";
                    }
                    else if (playerSum > dealerSum){
                        message = "You Win!";
                    }
                    else if (dealerSum > playerSum){
                        message = "You Lose!";
                    }
                    else if(dealerSum == playerSum){
                        message = "It's a Tie!";
                    }

                    g.setFont(new Font("Arial", Font.PLAIN, 30));
                    g.setColor(Color.white);
                    g.drawString(message, 220, 250);
                }

            }catch(Exception e){
                e.printStackTrace();
            }
        }
    };

    JPanel buttonPanel = new JPanel();
    JButton hitbutton = new JButton("Hit");
    JButton staybutton = new JButton("Stay");


    BlackJack(){
        startGame();

        frame.setVisible(true);
        frame.setSize(boardWidth, boarderHeight);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        gamepanel.setLayout(new BorderLayout());
        gamepanel.setBackground(new Color(53, 101, 77));
        frame.add(gamepanel);

        hitbutton.setFocusable(false);
        buttonPanel.add(hitbutton);
        staybutton.setFocusable(false);
        buttonPanel.add(staybutton);
        frame.add(buttonPanel, BorderLayout.SOUTH);

        hitbutton.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                Card card = deck.remove(deck.size()-1);
                playerSum += card.getValue();
                playerAceCount += card.isAce()? 1 : 0;
                playerHand.add(card);
                if (reducePlayerAce() > 21){
                    hitbutton.setEnabled(false);
                }

                gamepanel.repaint();

            }
        });

        staybutton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                hitbutton.setEnabled(false);
                staybutton.setEnabled(false);

                while (dealerSum <17){
                    Card card = deck.remove(deck.size()-1);
                    dealerSum += card.getValue();
                    dealerAceCount += card.isAce() ? 1 : 0;
                    dealerHand.add(card);
                }
                gamepanel.repaint();
            }
        });

        gamepanel.repaint();
    }


    public void startGame(){
        //deck
        buildDeck();
        shuffleDeck();

        //dealer
        dealerHand = new ArrayList<Card>();
        dealerSum = 0;
        dealerAceCount = 0;
        
        hiddenCard = deck.remove(deck.size()-1); //remove card at last index
        dealerSum += hiddenCard.getValue();
        dealerAceCount += hiddenCard.isAce() ? 1 : 0;

        Card card = deck.remove(deck.size()-1);
        dealerSum += card.getValue();
        dealerAceCount += card.isAce() ? 1 : 0;
        dealerHand.add(card);

        System.out.println("DEALER: ");
        System.out.println(hiddenCard);
        System.out.println(dealerHand);
        System.out.println(dealerSum);
        System.out.println(dealerAceCount);

        //player
        playerHand = new ArrayList<Card>();
        playerSum = 0;
        playerAceCount = 0;

        for(int i=0; i<2; i++){
            card = deck.remove(deck.size()-1);
            playerSum += card.getValue();
            playerAceCount += card.isAce() ? 1 : 0;
            playerHand.add(card);

        }

        System.out.println("PLAYER: ");
        System.out.println(playerHand);
        System.out.println(playerSum);
        System.out.println(playerAceCount);

    }

    public void buildDeck(){
        deck = new ArrayList<Card>();
        String [] values = ("2,3,4,5,6,7,8,9,10,J,Q,K,A").split(",");
        String [] types = ("H,D,C,S").split(",");

        for(int i=0; i<types.length; i++){
            for(int j=0; j<values.length; j++){
                Card card = new Card(values[j], types[i]);
                deck.add(card);
            }
        }

        System.out.println("BUILD DECK: ");
        System.out.println(deck);
        
    }

    public void shuffleDeck(){
        for(int i=0; i<deck.size(); i++){
            int j = random.nextInt(deck.size());
            Card currCard = deck.get(i);
            Card randomCard = deck.get(j);
            deck.set(i, randomCard);
            deck.set(j, currCard);
        }

        System.out.println("AFTER SHUFFLE");
        System.out.println(deck);
    }

    public int reducePlayerAce(){
        while (playerSum > 21 && playerAceCount > 0){
            playerSum -=10;
            playerAceCount -=1;
        }
        return playerSum;
    }

    public int reduceDealerAce(){
        while (dealerSum > 21 && dealerAceCount > 0){
            dealerSum -=10;
            dealerAceCount -=1;
        }
        return dealerSum;
    }

}
