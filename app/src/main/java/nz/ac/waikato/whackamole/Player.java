package nz.ac.waikato.whackamole;

import android.graphics.drawable.Drawable;

/**
 * A completed game score, ready to be placed on the leaderboard.
 *
 * <p>The player's avatar is kept as a {@link Drawable} because the six
 * supplied mole colours are used directly as images; no colour value needs to
 * be reconstructed when the leaderboard is drawn.</p>
 */
public class Player {

    /** Name entered by the player. */
    private final String playerName;

    /** Mole image chosen by the player. */
    private final Drawable playerAvatar;

    /** Final score of the completed game. */
    private final int playerScore;

    /**
     * Creates one leaderboard entry.
     *
     * @param name   player name
     * @param avatar chosen avatar image
     * @param score  final score
     */
    public Player(String name, Drawable avatar, int score) {
        playerName = name;
        playerAvatar = avatar;
        playerScore = score;
    }

    /** Returns the player's name. */
    public String getPlayerName() {
        return playerName;
    }

    /** Returns the player's chosen avatar. */
    public Drawable getPlayerAvatar() {
        return playerAvatar;
    }

    /** Returns the player's final score. */
    public int getPlayerScore() {
        return playerScore;
    }
}
