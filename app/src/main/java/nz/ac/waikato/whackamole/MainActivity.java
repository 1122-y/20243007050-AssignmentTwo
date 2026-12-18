package nz.ac.waikato.whackamole;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Home screen of the Whack-a-Mole application.
 *
 * <p>The screen only offers the two top-level actions: start a game or open
 * the leaderboard. Both click handlers are referenced directly from
 * {@code activity_main.xml} so the layout and the class stay easy to match
 * against the supplied XML layout diagram.</p>
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    /**
     * Starts a new game when the "Play Game" button is clicked.
     *
     * @param view the clicked button
     */
    public void onClickPlay(View view) {
        startActivity(new Intent(this, GameActivity.class));
    }

    /**
     * Opens the leaderboard when the "Leaderboard" button is clicked.
     *
     * @param view the clicked button
     */
    public void onClickLeaderboard(View view) {
        startActivity(new Intent(this, LeaderboardActivity.class));
    }
}
