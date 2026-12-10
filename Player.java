import java.util.Random;

public class Player {
    private final String name;
    private int matches;
    private int wins;

    public Player(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
        this.name = name.trim();
    }

    public String getName() { return name; }
    public boolean isBot() { return false; }

    // Polymorphism: a bot overrides this method instead of reading input.
    public int chooseGuess(Main.ConsoleInput input, Random random,
                           int firstGuess, int max) {
        return input.number(name + " - cards (1-" + max + "): ", 1, max);
    }

    public static final class BotPlayer extends Player {
        public BotPlayer(String name) { super(name); }
        @Override
        public boolean isBot() { return true; }
        @Override
        public int chooseGuess(Main.ConsoleInput input, Random random,
                               int firstGuess, int max) {
            int guess = firstGuess > 0 ? firstGuess + RuleConfig.BOT_OFFSET
                    : RuleConfig.BOT_MIN + random.nextInt(
                    RuleConfig.BOT_MAX - RuleConfig.BOT_MIN + 1);
            if (guess > max) throw new IllegalStateException("Not enough cards");
            return guess;
        }
    }
    public int getMatches() { return matches; }
    public int getWins() { return wins; }
    public double winPercentage() {
        if (matches == 0) return 0.0;
        return 100.0 * wins / matches;
    }

    public void recordMatch(boolean won) {
        matches++;
        if (won) wins++;
    }
}
