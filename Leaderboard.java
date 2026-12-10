public class Leaderboard {
    private Player[] players = new Player[10];
    private Player[] nameIndex = new Player[10];
    private Node<Game.MatchResult> firstNode, lastNode;


    private static class Node<T> {
        private final T data;
        private Node<T> next;
        private Node(T data) { this.data = data; }
    }
    private int playerCount;
    private int historyCount;


    public Player findSequential(String name) {
        for (int i = 0; i < playerCount; i++) {
            if (players[i].getName().equalsIgnoreCase(name)) return players[i];
        }
        return null;
    }


    public Player find(String name) {
        return binarySearch(name, 0, playerCount - 1);
    }

    private Player binarySearch(String name, int first, int last) {
        if (first > last) return null;
        int mid = first + (last - first) / 2;
        int comparison = name.compareToIgnoreCase(nameIndex[mid].getName());
        if (comparison == 0) return nameIndex[mid];
        if (comparison < 0) return binarySearch(name, first, mid - 1);
        return binarySearch(name, mid + 1, last);
    }

    public Player getOrCreate(String name, boolean bot) {
        Player existing = find(name.trim());
        if (existing != null) {
            if (existing.isBot() != bot) throw new IllegalArgumentException("Name already used");
            return existing;
        }
        if (playerCount == players.length) {
            Player[] bigger = new Player[players.length * 2];
            Player[] biggerIndex = new Player[bigger.length];
            for (int i = 0; i < playerCount; i++) {
                bigger[i] = players[i];
                biggerIndex[i] = nameIndex[i];
            }
            players = bigger;
            nameIndex = biggerIndex;
        }
        Player p = bot ? new Player.BotPlayer(name) : new Player(name);
        players[playerCount] = p;

        int i = playerCount;
        while (i > 0 && nameIndex[i - 1].getName().compareToIgnoreCase(p.getName()) > 0) {
            nameIndex[i] = nameIndex[i - 1];
            i--;
        }
        nameIndex[i] = p;
        playerCount++;
        return p;
    }

    public void record(Player a, Player b, int scoreA, int scoreB) {
        if (a == b || a.getName().equalsIgnoreCase(b.getName())) {
            throw new IllegalArgumentException("Players must be unique");
        }
        Node<Game.MatchResult> node = new Node<>(new Game.MatchResult(
                a.getName(), b.getName(), scoreA, scoreB));

        if (firstNode == null) firstNode = node;
        else lastNode.next = node;
        lastNode = node;
        historyCount++;
        a.recordMatch(scoreA < scoreB);
        b.recordMatch(scoreB < scoreA);
    }

    public int getHistoryCount() { return historyCount; }

    private Player[] copyPlayers() {
        Player[] copy = new Player[playerCount];
        for (int i = 0; i < playerCount; i++) copy[i] = players[i];
        return copy;
    }

    public Player[] rankedPlayers() {
        Player[] sorted = copyPlayers();
        new Sorter().insertionSort(sorted);
        return sorted;
    }


    public enum Algorithm { BUBBLE, SELECTION, INSERTION, SHELL, MERGE, QUICK }


    public static class Sorter {
        private long comparisons, writes;

        private int compare(Player a, Player b) {
            comparisons++;
            return order(a, b);
        }
        private int order(Player a, Player b) {
            int result = Integer.compare(b.getWins(), a.getWins());
            if (result != 0) return result;
            return a.getName().compareToIgnoreCase(b.getName());
        }
        private void write(Player[] a, int i, Player p) { a[i] = p; writes++; }
        private void swap(Player[] a, int i, int j) {
            if (i == j) return;
            Player temp = a[i];
            write(a, i, a[j]);
            write(a, j, temp);
        }
        public boolean isSorted(Player[] a) {
            for (int i = 1; i < a.length; i++) if (order(a[i-1], a[i]) > 0) return false;
            return true;
        }
        public void sort(Player[] a, Algorithm algorithm) {
            comparisons = writes = 0;
            switch (algorithm) {
                case BUBBLE: bubbleSort(a); break;
                case SELECTION: selectionSort(a); break;
                case INSERTION: insertionSort(a); break;
                case SHELL: shellSort(a); break;
                case MERGE: mergeSort(a, new Player[a.length], 0, a.length - 1); break;
                case QUICK: quickSort(a, 0, a.length - 1); break;
            }
        }
        private void bubbleSort(Player[] a) {
            for (int end = a.length - 1; end > 0; end--) {
                boolean swapped = false;
                for (int i = 0; i < end; i++) {
                    if (compare(a[i], a[i+1]) > 0) { swap(a, i, i+1); swapped = true; }
                }
                if (!swapped) break;
            }
        }
        private void selectionSort(Player[] a) {
            for (int i = 0; i < a.length - 1; i++) {
                int best = i;
                for (int j = i + 1; j < a.length; j++) if (compare(a[j], a[best]) < 0) best = j;
                swap(a, i, best);
            }
        }
        private void insertionSort(Player[] a) {
            for (int i = 1; i < a.length; i++) {
                Player current = a[i];
                int j = i - 1;
                while (j >= 0 && compare(a[j], current) > 0) { write(a, j+1, a[j]); j--; }
                write(a, j+1, current);
            }
        }
        private void shellSort(Player[] a) {
            for (int gap = a.length / 2; gap > 0; gap /= 2) {
                for (int i = gap; i < a.length; i++) {
                    Player current = a[i];
                    int j = i;
                    while (j >= gap && compare(a[j-gap], current) > 0) {
                        write(a, j, a[j-gap]); j -= gap;
                    }
                    write(a, j, current);
                }
            }
        }
        private void mergeSort(Player[] a, Player[] temp, int first, int last) {
            if (first >= last) return;
            int mid = first + (last - first) / 2;
            mergeSort(a, temp, first, mid);
            mergeSort(a, temp, mid+1, last);
            int i = first, j = mid+1, k = first;
            while (i <= mid && j <= last) {
                if (compare(a[i], a[j]) <= 0) write(temp, k++, a[i++]);
                else write(temp, k++, a[j++]);
            }
            while (i <= mid) write(temp, k++, a[i++]);
            while (j <= last) write(temp, k++, a[j++]);
            for (k = first; k <= last; k++) write(a, k, temp[k]);
        }
        private void quickSort(Player[] a, int first, int last) {
            if (first >= last) return;
            Player pivot = a[first + (last-first)/2];
            int i = first, j = last;
            while (i <= j) {
                while (compare(a[i], pivot) < 0) i++;
                while (compare(a[j], pivot) > 0) j--;
                if (i <= j) { swap(a, i, j); i++; j--; }
            }
            if (first < j) quickSort(a, first, j);
            if (i < last) quickSort(a, i, last);
        }
    }

    public void show(int minimumExclusive) {
        System.out.printf("%-20s %8s %8s %8s%n",
                          "Player", "Played", "Wins", "Win %");
        boolean found = false;
        for (Player p : rankedPlayers()) {
            if (p.getWins() > minimumExclusive) {
                printPlayer(p);
                found = true;
            }
        }
        if (!found) System.out.println("No matching players.");
    }

    private void printPlayer(Player p) {
        System.out.printf("%-20s %8d %8d %7.1f%%%n", p.getName(),
                p.getMatches(), p.getWins(), p.winPercentage());
    }

    public void showHistory(String name) {
        Player p = find(name);
        if (p == null) {
            System.out.println("Player not found.");
            return;
        }
        printPlayer(p);
        for (Node<Game.MatchResult> node = firstNode; node != null; node = node.next) {
            if (node.data.involves(name)) System.out.println(node.data);
        }
        if (p.getMatches() == 0) System.out.println("No matches yet.");
    }

    public void compare(String nameA, String nameB) {
        Player a = find(nameA);
        Player b = find(nameB);
        if (a == null || b == null || a == b) {
            System.out.println("Enter two different existing players.");
            return;
        }
        System.out.println("Overall statistics (name / played / wins / %)");
        printPlayer(a);
        printPlayer(b);
        int meetings = 0, winsA = 0, winsB = 0;
        for (Node<Game.MatchResult> node = firstNode; node != null; node = node.next) {
            Game.MatchResult m = node.data;
            if (m.involves(nameA) && m.involves(nameB)) {
                meetings++;
                if (m.score1() != m.score2()) {
                    if (m.winner().equalsIgnoreCase(a.getName())) winsA++;
                    else winsB++;
                }
            }
        }
        System.out.printf("Head-to-head: %d matches, %d vs %d wins, "
                + "%d draws%n", meetings, winsA, winsB,
                meetings - winsA - winsB);
        if (meetings > 0) {
            System.out.printf("Head-to-head win %%: %s %.1f%% | %s %.1f%%%n",
                    a.getName(), 100.0 * winsA / meetings,
                    b.getName(), 100.0 * winsB / meetings);
        }
    }
}
