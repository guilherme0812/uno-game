package app.model;

public class Roles {
    public static boolean canPlay(Card card, Card cardOnTop, Color actualColor) {
        if (card.getType() == Type.WILD || card.getType() == Type.WILD_DRAW_FOUR) {
            return true;
        } else if (card.getColor() == actualColor) {
            return true;
        } else if (card.getType() == Type.NUMBER && cardOnTop.getType() == Type.NUMBER) {
            return card.getNumber() == cardOnTop.getNumber();
        }

        IO.println("Test others");
        return card.getType() == cardOnTop.getType();
    }
}
