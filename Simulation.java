import java.util.Random;

public class Simulation {
    private final Random random;
    private final Leaderboard board;
    private final Game game;

    public Simulation(Random random, Leaderboard board, Game game) {
        this.random = random;
        this.board = board;
        this.game = game;
    }

    public Player bot(int id) {
        if (id < 1 || id > RuleConfig.BOT_COUNT) {
            throw new IllegalArgumentException("Invalid bot number");
        }
        return board.getOrCreate("BotPlayer" + id, true);
    }

    public void run(int count) {
        if (count < 1 || count > 10000) {
            throw new IllegalArgumentException("Use 1-10000 matches");
        }
        int draws = 0;
        long start = System.nanoTime();
        for (int i = 0; i < count; i++) {
            int a = 1 + random.nextInt(RuleConfig.BOT_COUNT);
            int b;
            do {
                b = 1 + random.nextInt(RuleConfig.BOT_COUNT);
            } while (a == b);

            // Reuse normal match rules; suppress round-by-round output.
            Game.MatchResult result = game.play(bot(a), bot(b), false);
            if (result.score1() == result.score2()) draws++;
        }
        long elapsed = System.nanoTime() - start;
        System.out.printf("Simulation elapsed: %.3f ms%n", elapsed / 1000000.0);
        System.out.println("Completed " + count + " matches; "
                + draws + " draws. Results saved for this session.");
        board.show(-1);
    }
}
