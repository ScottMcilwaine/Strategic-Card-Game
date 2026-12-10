import java.util.Random;

public class Game {
    private final Random random;
    private final Main.ConsoleInput input;
    private final Leaderboard leaderboard;

    public Game(Random random, Main.ConsoleInput input,
                     Leaderboard leaderboard) {
        this.random = random;
        this.input = input;
        this.leaderboard = leaderboard;
    }

    private int guess(Player p, int firstGuess, int max) {
        return p.chooseGuess(input, random, firstGuess, max);
    }

    // Practice is independent of match statistics (Level 1).
    public void practice() {
        Deck deck = new Deck(random);
        deck.shuffle();
        int target = RuleConfig.INITIAL_TARGET;
        Player practice = new Player("Practice player");
        System.out.println("Single-round practice | Target: " + target);
        turn(practice, deck, guess(practice, 0, deck.remaining()), target, true);
    }

    private RoundResult turn(Player p, Deck deck, int count,
                             int target, boolean verbose) {
        Card[] hand = deck.draw(count);
        RoundResult result = evaluate(hand, target);
        if (verbose) {
            System.out.println(p.getName() + " drew " + count + " cards:");
            int originalTotal = 0;
            for (Card card : hand) {
                System.out.println("  " + card);
                originalTotal += card.getValue();
            }
            System.out.print("  Ranked hand: ");
            for (Card card : Deck.sortedHand(hand)) {
                System.out.print(card + "; ");
            }
            System.out.println();
            if (originalTotal != result.roundTotal()) {
                System.out.println("Ace optimisation: " + originalTotal
                        + " -> " + result.roundTotal());
            }
            System.out.println("Total: " + result.roundTotal()
                    + " | " + result.scoringType()
                    + " | Score: " + result.roundScore());
        }
        return result;
    }

    public MatchResult play(Player a, Player b, boolean verbose) {
        if (a == b || a.getName().equalsIgnoreCase(b.getName())) {
            throw new IllegalArgumentException("Players must be unique");
        }
        int target = RuleConfig.INITIAL_TARGET;
        int scoreA = 0, scoreB = 0;
        boolean aFirst = random.nextBoolean();
        Deck deck = new Deck(random);

        for (int round = 1; round <= RuleConfig.ROUNDS; round++) {
            deck.restock();
            deck.shuffle();
            Player first = aFirst ? a : b;
            Player second = aFirst ? b : a;
            if (verbose) {
                System.out.println("\nRound " + round + " | Target " + target
                        + " | First: " + first.getName());
            }
            // Always leave cards for the second player. If a bot is
            // second, reserve enough for firstGuess + BOT_OFFSET.
            int maxFirst = deck.remaining() - 1;
            if (second.isBot()) {
                maxFirst = (deck.remaining() - RuleConfig.BOT_OFFSET) / 2;
            }
            int firstGuess = guess(first, 0, maxFirst);
            RoundResult r1 = turn(first, deck, firstGuess, target, verbose);
            int secondGuess = guess(second, firstGuess, deck.remaining());
            RoundResult r2 = turn(second, deck, secondGuess, target, verbose);

            if (aFirst) {
                scoreA += r1.roundScore();
                scoreB += r2.roundScore();
            } else {
                scoreB += r1.roundScore();
                scoreA += r2.roundScore();
            }
            int newTarget = nextTarget(target, r1, r2);
            if (verbose) {
                System.out.println("Match scores: " + a.getName() + " "
                        + scoreA + " | " + b.getName() + " " + scoreB);
                if (round < RuleConfig.ROUNDS) {
                    System.out.println("Next target: " + newTarget);
                }
            }
            target = newTarget;
            aFirst = !aFirst;
        }
        leaderboard.record(a, b, scoreA, scoreB);
        MatchResult result = new MatchResult(a.getName(), b.getName(),
                                             scoreA, scoreB);
        if (verbose) System.out.println("\nFinal: " + result);
        return result;
    }

    // Scoring types and records are nested so only eight source files are needed.
    public enum ScoringType {
        PERFECT_GUESS, UNDER, OVER
    }

    public record RoundResult(ScoringType scoringType,
                              int roundTotal, int roundScore) { }

    public record MatchResult(String player1, String player2,
                              int score1, int score2) {
        public String winner() {
            if (score1 < score2) return player1;
            if (score2 < score1) return player2;
            return "Draw";
        }

        public boolean involves(String name) {
            return player1.equalsIgnoreCase(name) ||
                   player2.equalsIgnoreCase(name);
        }

        @Override
        public String toString() {
            return player1 + " " + score1 + " vs " + player2 + " "
                    + score2 + " | Result: " + winner();
        }
    }

    public RoundResult score(int total, int target) {
        if (total == target) {
            return new RoundResult(ScoringType.PERFECT_GUESS, total,
                                   RuleConfig.PERFECT_BONUS);
        }
        if (total < target) {
            return new RoundResult(ScoringType.UNDER, total,
                                   target - total);
        }
        return new RoundResult(ScoringType.OVER, total,
                (total - target) * RuleConfig.OVERSHOOT_MULTIPLIER);
    }

    public RoundResult evaluate(Card[] hand, int target) {
        int total = 0;
        // A rank-frequency array is a compact bag-style count of the hand.
        int[] frequency = new int[Card.Rank.values().length];
        for (Card card : hand) {
            total += card.getValue();
            frequency[card.getRank().ordinal()]++;
        }
        int aces = frequency[Card.Rank.ACE.ordinal()];
        return optimiseAces(total, aces, target, score(total, target));
    }

    // Each recursive call reduces one more Ace; at most four calls per deck.
    private RoundResult optimiseAces(int total, int remainingAces, int target,
                                     RoundResult best) {
        if (remainingAces == 0) return best;
        RoundResult candidate = score(total - 10, target);
        int distance = Math.abs(candidate.roundTotal() - target);
        int bestDistance = Math.abs(best.roundTotal() - target);
        // Follow Level 3: closest total; lower score breaks a tie.
        if (distance < bestDistance ||
                (distance == bestDistance &&
                 candidate.roundScore() < best.roundScore())) {
            best = candidate;
        }
        return optimiseAces(total - 10, remainingAces - 1, target, best);
    }

    public int nextTarget(int target, RoundResult a, RoundResult b) {
        if (a.scoringType() == ScoringType.UNDER &&
            b.scoringType() == ScoringType.UNDER) {
            return target + RuleConfig.UNDERSHOOT_SHIFT;
        }
        if (a.scoringType() == ScoringType.OVER &&
            b.scoringType() == ScoringType.OVER) {
            return target + RuleConfig.OVERSHOOT_SHIFT;
        }
        return target;
    }
}
