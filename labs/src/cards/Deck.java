package cards;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Deck {
    private final List<Card> cards = new ArrayList<>();

    public Deck() {
        for (Card.Suit suit : Card.Suit.values()) {
            for (Card.Rank rank : Card.Rank.values()) {
                cards.add(new Card(rank, suit));
            }
        }
    }

    public void shuffle() {
        Collections.shuffle(cards);
    }

    public Card deal() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("В колоде закончились карты.");
        }
        return cards.remove(cards.size() - 1);
    }

    public boolean returnCard(Card card) {
        Objects.requireNonNull(card);
        if (cards.contains(card)) {
            return false;
        }
        cards.add(card);
        return true;
    }

    public int size() {
        return cards.size();
    }

    public static void main(String[] args) {
        Deck deck = new Deck();
        deck.shuffle();
        List<Card> hand = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            hand.add(deck.deal());
        }
        System.out.println("Карты на руках: " + hand);
        System.out.println("Карт в колоде после раздачи: " + deck.size());

        Card card = hand.remove(0);
        System.out.println("Карта возвращена: " + deck.returnCard(card));
        System.out.println("Дубликат принят: " + deck.returnCard(card));
        System.out.println("Карт в колоде: " + deck.size());
    }
}
