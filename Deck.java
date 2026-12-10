import java.util.Random;

public class Deck {
    private final Card[] cards = new Card[52];
    private final Random random;
    private int top; // Array-based stack: top is the number of cards remaining.

    public Deck(Random random) {
        this.random = random;
        restock();
    }

    public void restock() {
        int index = 0;
        for (Card.Suit suit : Card.Suit.values()) {
            for (Card.Rank rank : Card.Rank.values()) {
                cards[index++] = new Card(rank, suit);
            }
        }
        top = cards.length;
    }

    public void shuffle() {
        if (top != cards.length) {
            throw new IllegalStateException("Restock before shuffling");
        }
        // Fisher-Yates: choose one remaining card for each position.
        for (int i = cards.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Card temp = cards[i];
            cards[i] = cards[j];
            cards[j] = temp;
        }
    }

    public int remaining() { return top; }

    public Card dealCard() {
        if (remaining() == 0) {
            throw new IllegalStateException("Deck is empty");
        }
        Card card = cards[--top];
        cards[top] = null; // Release the reference after popping.
        return card;
    }

    // Insertion sort using Comparable<Card>; original draw order stays intact.
    public static Card[] sortedHand(Card[] hand) {
        Card[] sorted = hand.clone();
        for (int i = 1; i < sorted.length; i++) {
            Card current = sorted[i];
            int j = i - 1;
            while (j >= 0 && sorted[j].compareTo(current) > 0) {
                sorted[j + 1] = sorted[j];
                j--;
            }
            sorted[j + 1] = current;
        }
        return sorted;
    }

    public Card[] draw(int count) {
        if (count < 1 || count > remaining()) {
            throw new IllegalArgumentException("Invalid card count");
        }
        Card[] hand = new Card[count];
        for (int i = 0; i < count; i++) hand[i] = dealCard();
        return hand;
    }
}
