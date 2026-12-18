package nz.ac.waikato.whackamole;

import java.util.ArrayList;

/**
 * In-memory leaderboard shared by the whole application.
 *
 * <p>The class is a singleton because only one ranking should exist while the
 * app is running. It keeps at most {@value #MAX_LEADERBOARD_SIZE} entries in
 * descending score order; adding a new score sorts the list and drops the
 * lowest score when the leaderboard is full.</p>
 */
public class Leaderboard {

    /** The one leaderboard instance for this application process. */
    private static Leaderboard leaderboardInstance;

    /** Number of entries that fit on the leaderboard screen. */
    private static final int MAX_LEADERBOARD_SIZE = 5;

    /** Scores in descending order. */
    private final ArrayList<Player> leaderboard;

    /** Creates the empty leaderboard; use {@link #getInstance()} instead. */
    private Leaderboard() {
        leaderboard = new ArrayList<>();
    }

    /**
     * Returns the shared leaderboard, creating it the first time it is
     * requested.
     */
    public static Leaderboard getInstance() {
        if (leaderboardInstance == null) {
            leaderboardInstance = new Leaderboard();
        }
        return leaderboardInstance;
    }

    /**
     * Adds a score, keeps the list sorted and removes the lowest entry when
     * more than five scores are present.
     *
     * @param newPlayer the completed game to add
     */
    public void updateLeaderboard(Player newPlayer) {
        leaderboard.add(newPlayer);
        leaderboard.sort((first, second) ->
                Integer.compare(second.getPlayerScore(), first.getPlayerScore()));

        while (leaderboard.size() > MAX_LEADERBOARD_SIZE) {
            leaderboard.remove(leaderboard.size() - 1);
        }
    }

    /** Returns the scores, highest first. */
    public ArrayList<Player> getLeaderboard() {
        return leaderboard;
    }
}
