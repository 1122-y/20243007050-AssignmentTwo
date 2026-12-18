package nz.ac.waikato.whackamole;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;

/**
 * Owns the rules and timing of one 30-second game.
 *
 * <p>{@link GameActivity} creates one instance and supplies the nine hole
 * views plus the timer and score labels. This class then drives the game:
 * a {@link CountDownTimer} counts down the game duration while a
 * {@link Handler} repeatedly moves a random mole to a new hole. Clicks on the
 * holes are handled here so the score can only change while a mole is visible
 * and the game is still running.</p>
 */
public class GameLogic {

    /** How long each mole stays on screen, in milliseconds. */
    private static final long MOLE_DISPLAY_TIME = 1000L;

    /** Total length of a game, in milliseconds. */
    private static final long GAME_DURATION = 30000L;

    /** Score accumulated in the current game. */
    private int currentScore;

    /** Whole seconds remaining in the current game. */
    private int timeRemaining;

    /** Index of the visible mole, or -1 when every hole is empty. */
    private int currentMoleIndex;

    /** Schedules the repeating mole loop. */
    private final Handler moleHandler;

    /** The task that moves the mole to a new random hole. */
    private final Runnable moleRunnable;

    /** Counts down the game and ends it. */
    private CountDownTimer gameTimer;

    /** Used to pick a random hole. */
    private final Random random;

    /** The nine holes in the grid. */
    private final ArrayList<Mole> moles;

    /** Label that shows the current score. */
    private final TextView scoreTextView;

    /** Label that shows the seconds remaining. */
    private final TextView timerTextView;

    /** Whether a game is currently in progress. */
    private boolean isGameRunning;

    /** Activity context used to open the player screen when the game ends. */
    private final Context context;

    /**
     * Creates the game and wires one click listener to each hole.
     *
     * @param context      activity that owns this game
     * @param moleViews    the nine hole views, in grid order
     * @param scoreText    label that displays the score
     * @param timerText    label that displays the time left
     */
    public GameLogic(Context context, ArrayList<ImageView> moleViews,
                     TextView scoreText, TextView timerText) {
        this.context = context;
        this.scoreTextView = scoreText;
        this.timerTextView = timerText;
        this.random = new Random();
        this.moles = new ArrayList<>();
        this.moleHandler = new Handler(Looper.getMainLooper());

        for (int i = 0; i < moleViews.size(); i++) {
            final Mole mole = new Mole(i, moleViews.get(i));
            moles.add(mole);

            // Checking isGameRunning and isVisible prevents clicks on an
            // empty hole or a click after the timer has finished from scoring.
            mole.getImageView().setOnClickListener(view -> {
                if (isGameRunning && mole.isVisible()) {
                    currentScore++;
                    hideMole();
                    updateScoreText();
                }
            });
        }

        this.moleRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isGameRunning) {
                    return;
                }

                int previousIndex = currentMoleIndex;
                hideMole();
                if (!moles.isEmpty()) {
                    int nextIndex = random.nextInt(moles.size());
                    // Never keep the mole in the same hole on consecutive
                    // turns, which makes the game feel more active.
                    while (moles.size() > 1 && nextIndex == previousIndex) {
                        nextIndex = random.nextInt(moles.size());
                    }
                    showMole(nextIndex);
                }
                moleHandler.postDelayed(this, MOLE_DISPLAY_TIME);
            }
        };
    }

    /**
     * Resets the score, starts the countdown and starts the mole loop.
     */
    public void startGame() {
        if (isGameRunning) {
            return;
        }

        currentScore = 0;
        currentMoleIndex = -1;
        isGameRunning = true;
        for (Mole mole : moles) {
            mole.setVisible(false);
        }

        updateScoreText();
        startTimer();
        startMoleLoop();
    }

    /**
     * Starts a 30-second countdown, updating the time label every second.
     */
    public void startTimer() {
        if (gameTimer != null) {
            gameTimer.cancel();
        }

        gameTimer = new CountDownTimer(GAME_DURATION, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemaining = (int) (millisUntilFinished / 1000L);
                timerTextView.setText(context.getString(
                        R.string.time_format, timeRemaining));
            }

            @Override
            public void onFinish() {
                // A cancelled timer can occasionally still deliver the final
                // callback; do not navigate after the game was stopped early.
                if (!isGameRunning) {
                    return;
                }
                timeRemaining = 0;
                timerTextView.setText(context.getString(
                        R.string.time_format, 0));
                isGameRunning = false;
                stopMoleLoop();
                hideMole();
                gameTimer = null;
                openPlayerScreen();
            }
        }.start();
    }

    /** Starts showing a new random mole immediately and then once a second. */
    private void startMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
        moleHandler.post(moleRunnable);
    }

    /** Cancels the pending mole task. */
    private void stopMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
    }

    /**
     * Shows the mole at the given position, hiding any visible mole first.
     *
     * @param index hole to show, from 0 to 8
     */
    private void showMole(int index) {
        if (index < 0 || index >= moles.size()) {
            return;
        }
        hideMole();
        currentMoleIndex = index;
        moles.get(index).setVisible(true);
    }

    /** Hides the visible mole, if there is one. */
    private void hideMole() {
        if (currentMoleIndex >= 0 && currentMoleIndex < moles.size()) {
            moles.get(currentMoleIndex).setVisible(false);
        }
        currentMoleIndex = -1;
    }

    /** Writes the current score into the score label. */
    private void updateScoreText() {
        scoreTextView.setText(context.getString(R.string.score_format, currentScore));
    }

    /**
     * Stops the timers and hides the mole.
     *
     * <p>Called when the player leaves the game early so that no callback can
     * arrive after the activity has been destroyed.</p>
     */
    public void stopGame() {
        isGameRunning = false;
        stopMoleLoop();
        hideMole();
        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }
    }

    /** Opens the player screen with the final score. */
    private void openPlayerScreen() {
        Intent intent = new Intent(context, PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_FINAL_SCORE, currentScore);
        if (context instanceof Activity) {
            context.startActivity(intent);
            ((Activity) context).finish();
        } else {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        }
    }
}
