package nz.ac.waikato.whackamole;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/**
 * Displays the game screen and delegates the rules to {@link GameLogic}.
 *
 * <p>The nine holes are collected in grid order and passed to the game logic,
 * which starts the countdown and the mole loop immediately.</p>
 */
public class GameActivity extends AppCompatActivity {

    /** Rules, timer and mole loop for the current game. */
    private GameLogic gameLogic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        int[] moleViewIds = {
                R.id.iv_without_mole_01, R.id.iv_without_mole_02,
                R.id.iv_without_mole_03, R.id.iv_without_mole_04,
                R.id.iv_without_mole_05, R.id.iv_without_mole_06,
                R.id.iv_without_mole_07, R.id.iv_without_mole_08,
                R.id.iv_without_mole_09
        };

        ArrayList<ImageView> moleViews = new ArrayList<>();
        for (int moleViewId : moleViewIds) {
            moleViews.add(findViewById(moleViewId));
        }

        TextView scoreText = findViewById(R.id.tv_score_text);
        TextView timerText = findViewById(R.id.tv_timer_text);
        gameLogic = new GameLogic(this, moleViews, scoreText, timerText);
        gameLogic.startGame();
    }

    @Override
    protected void onDestroy() {
        // Also covers leaving the game with the back button early. Without
        // this the Handler and CountDownTimer could outlive the activity.
        if (gameLogic != null) {
            gameLogic.stopGame();
        }
        super.onDestroy();
    }
}
