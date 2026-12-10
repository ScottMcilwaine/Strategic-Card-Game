// COM498 Coursework 2 - Variant D (student ID ends in 9).
// AI-assisted reference example; review, adapt and acknowledge assistance.
import java.util.Random;
import java.util.Scanner;
import java.util.NoSuchElementException;

public class Main {
    private final Random random = new Random();
    private final ConsoleInput input = new ConsoleInput();
    private final Leaderboard board = new Leaderboard();
    private final Game game = new Game(random, input, board);

    private final Simulation simulation = new Simulation(random, board, game);

    public static void main(String[] args) {
        try {
            new Main().run();
        } catch (NoSuchElementException e) {
            System.out.println("\nInput ended. Goodbye!");
        }
    }

    private void run() {
        System.out.println("Payload Pursuit - Variant " + RuleConfig.VARIANT);
        int choice;
        do {
            System.out.println("\n1. Play Match\n2. View Leaderboard"
                    + "\n3. Run a Simulation\n4. Compare Two Players"
                    + "\n5. Search Player History"
                    + "\n6. List Players with > x Match Wins\n7. Exit\n8. Compare Sorting Algorithms\n9. Single-Player Practice");
            choice = input.number("Choice: ", 1, 9);
            switch (choice) {
                case 1: playMatch(); break;
                case 2: board.show(-1); break;
                case 3: simulation.run(input.number(
                        "Number of matches (1-10000): ", 1, 10000)); break;
                case 4: board.compare(input.name("First name: "),
                                      input.name("Second name: ")); break;
                case 5: board.showHistory(input.name("Player name: ")); break;
                case 6: board.show(input.number("More than how many wins? ",
                                                0, Integer.MAX_VALUE)); break;
                case 7: System.out.println("Goodbye!"); break;
                case 8: board.analyseAlgorithms(); break;
                case 9: game.practice(); break;
            }
        } while (choice != 7);
    }

    private boolean reservedName(String name) {
        for (int i = 1; i <= RuleConfig.BOT_COUNT; i++) {
            if (name.equalsIgnoreCase("BotPlayer" + i)) return true;
        }
        return false;
    }

    private Player human(String prompt, Player other) {
        while (true) {
            String name = input.name(prompt);
            if (reservedName(name) ||
                (other != null && name.equalsIgnoreCase(other.getName()))) {
                System.out.println("Choose a unique non-bot name.");
            } else {
                return board.getOrCreate(name, false);
            }
        }
    }

    private void playMatch() {
        Player a = human("Player 1 name: ", null);
        int type = input.number("Opponent: 1. Human 2. Bot: ", 1, 2);
        Player b;
        if (type == 1) b = human("Player 2 name: ", a);
        else b = simulation.bot(input.number("Bot number: ", 1, RuleConfig.BOT_COUNT));
        game.play(a, b, true);
    }

    // One Scanner shared by menu and gameplay.
    public static class ConsoleInput {
        private final Scanner scanner = new Scanner(System.in);

        public String name(String prompt) {
            while (true) {
                System.out.print(prompt);
                String value = scanner.nextLine().trim();
                if (!value.isEmpty() && value.length() <= 20) return value;
                System.out.println("Enter a name of 1 to 20 characters.");
            }
        }

        public int number(String prompt, int min, int max) {
            while (true) {
                System.out.print(prompt);
                String value = scanner.nextLine().trim();
                try {
                    int n = Integer.parseInt(value);
                    if (n >= min && n <= max) return n;
                } catch (NumberFormatException e) {
                    // Invalid text: print the same message and retry.
                }
                System.out.println("Enter a whole number from "
                        + min + " to " + max + ".");
            }
        }
    }
}
