package Blackjack;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class CardImages {

    public static final Map<String, Image> CARDS = new HashMap<>();

    static {
        //System.out.println("Loading card images...");
        String[] values = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
        String[] types = {"C", "D", "H", "S"};
        for (String typ : types){
            for (String val : values){
                String cardKey = val + "-" + typ;
                CARDS.put(cardKey, loadImage("/cards/" + cardKey + ".png"));
            }
        }
        CARDS.put("BACK", loadImage("/cards/BACK.png"));
        //System.out.println("Images loaded successfully");
    }

    private static Image loadImage(String path) {
        try {
            return new ImageIcon(
                    Objects.requireNonNull(
                            CardImages.class.getResource(path)
                    )
            ).getImage();
        } catch (NullPointerException ex){
            ex.printStackTrace();
        }
        return null;
    }
}