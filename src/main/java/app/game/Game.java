package app.game;

import app.model.*;
import app.ui.Terminal;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Game {
    Deck deck = new Deck();
    List<Card> discardPile = new ArrayList<>();
    List<Player> players = new ArrayList<>();
    Terminal terminal;

    Color actualColor;
    int direction = 1;
    int actual = 0;

    public Game(Terminal terminal) {
        this.terminal = terminal;
    }

    public void start() {
        var teste = Color.values();
        IO.println("teste");

        for (Color color : teste) {
            IO.println(color.toString());
        }

        this.settingPlayers();
        this.dealCards();
        this.turnOverTheTopCard();

        boolean end = false;

        while (!end) {
            end = playTurn();
        }

        IO.println(deck.getSize());
    }

    public void settingPlayers() {
        int qtd = this.terminal.readInt("How much players? ", 2, 6);
        for (int i = 0; i < qtd; i++) {
            Player player = new Player(this.terminal.readName(i));
            this.players.add(player);
        }
    }

    public void dealCards() {
        for (Player player : players) {
            int cardsQtd = 7;

            for (int cardInt = 0; cardInt < cardsQtd; cardInt++) {
                player.addCard(this.deck.draw());
            }

            IO.println(player.getName() + " have " + player.getCardsInHand().size() + " on hands");
        }
    }

    public void turnOverTheTopCard() {
        Card card = this.deck.draw();
        while (card.getType() != Type.NUMBER) {
            this.deck.returnCardToDeck(card);

            card = this.deck.draw();
        }
        this.actualColor = card.getColor();
        this.discardPile.add(card);
    }

    public boolean playTurn() {
        Player player = players.get(this.actual);
        Card lastCardInPile = this.discardPile.getLast();
        int initialCardOnHandsQtd = player.getCardsInHand().size();

        this.terminal.waitEnter("\n Turn of " + player.getName() + ". Press Enter when you want to start");
        this.terminal.showTable(discardPile.getLast(), actualColor);
        this.terminal.showHandPlayer(player);

        Card choosedCard = this.chooseCard(player);

        if (choosedCard == null) {
            // Dont't played in this turn
            advance(1);
            return false;
        }

        player.removeCard(choosedCard);
        discardPile.add(choosedCard);
        this.terminal.message(player.getName() + " played: " + this.terminal.formatCard(choosedCard));

        this.updateColor(choosedCard);

        if (player.getCardsInHand().isEmpty()) {
            this.terminal.notifyWinner(player);
            return true;
        }
        if (player.getCardsInHand().size() == 1) {
            this.terminal.message(player.getName() + " shouted UNO");
        }

        this.applyEffect(choosedCard);
        return false;
    }

    private Card chooseCard(Player player) {
        while (true) {
            int op = this.terminal.readToChooseCard(player.getCardsInHand().size());

            if (op == 0) {
                Optional<Card> choosedCard = this.drawCard();
                if (!choosedCard.isEmpty()) {
                    player.addCard(choosedCard.get());
                    return null;
                } else {
                    IO.println("END ");
                }
            }
            Card card = player.getCardsInHand().get(op - 1);

            if (Roles.canPlay(card, discardPile.getLast(), actualColor)) {
                return card;
            }

            this.terminal.message("This card can not be played. Try with other");
        }
    }

    private Optional<Card> drawCard() {
        if (this.deck.getSize() == 0) {
            return Optional.empty();
        }

        this.terminal.message("drawed a card");
        return Optional.of(this.deck.draw());
    }

    // effects methods
    private void updateColor(Card card) {
        if (card.getType() == Type.WILD || card.getType() == Type.WILD_DRAW_FOUR) {
            this.actualColor = this.terminal.readColor();
            this.terminal.message("New color: " + this.actualColor);
        } else {
            this.actualColor = card.getColor();
        }
    }

    private void applyEffect(Card card) {
        switch (card.getType()) {
            case SKIP:
                this.advance(2);
                break;
            case REVERSE:
                this.direction *= -1;
                this.advance(this.players.size() == 2 ? 2 : 1);
                break;
            case DRAW_TWO:
                this.forceDraw(2);
                break;
            case WILD_DRAW_FOUR:
                this.forceDraw(4);
                break;
            default:
                this.advance(1);
                break;
        }
    }

    private void forceDraw(int qtd) {
        Player victim = this.players.get(this.next());

        for (int i = 0; i > qtd; i++) {
            Optional<Card> card = this.drawCard();

            if (card.isEmpty()) {
                break;
            }

            victim.addCard(card.get());
        }

        this.advance(2);
    }

    private int next() {
        return Math.floorMod(this.actual + this.direction, players.size());
    }

    private void advance(int steps) {
        this.actual = Math.floorMod(this.actual + this.direction * steps, players.size());
    }
}
