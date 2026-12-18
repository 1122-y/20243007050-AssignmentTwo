package nz.ac.waikato.whackamole;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/**
 * Collects the name and avatar colour for a completed game.
 *
 * <p>The final score is passed from {@link GameActivity} in the activity's
 * intent. Once the form is valid, the score is added to the singleton
 * {@link Leaderboard} and the leaderboard screen is opened.</p>
 */
public class PlayerActivity extends AppCompatActivity {

    /** Intent extra containing the final score of the game that just ended. */
    public static final String EXTRA_FINAL_SCORE =
            "nz.ac.waikato.whackamole.extra.FINAL_SCORE";

    /** Label that shows the score achieved in the game. */
    private TextView tv_playerscore;

    /** Field where the player enters their name. */
    private EditText et_playername;

    /** Group of six avatar colour radio buttons. */
    private RadioGroup rg_avatar;

    /** Final score received from the game screen. */
    private int finalScore;

    /** Shared leaderboard that receives the new score. */
    private Leaderboard leaderboardInstance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        tv_playerscore = findViewById(R.id.tv_playerscore);
        et_playername = findViewById(R.id.et_playername);
        rg_avatar = findViewById(R.id.rg_avatar);

        finalScore = getIntent().getIntExtra(EXTRA_FINAL_SCORE, 0);
        tv_playerscore.setText(getString(R.string.score_format, finalScore));
        leaderboardInstance = Leaderboard.getInstance();
    }

    /**
     * Validates the form, adds the score to the leaderboard and shows the
     * leaderboard. This method is referenced by the Submit button in XML.
     *
     * @param view the clicked button
     */
    public void onclickSubmit(View view) {
        String playerName = et_playername.getText().toString().trim();
        if (playerName.isEmpty()) {
            Toast.makeText(this, R.string.error_name, Toast.LENGTH_SHORT).show();
            return;
        }

        int checkedRadioButtonId = rg_avatar.getCheckedRadioButtonId();
        if (checkedRadioButtonId == View.NO_ID) {
            Toast.makeText(this, R.string.error_avatar, Toast.LENGTH_SHORT).show();
            return;
        }

        // Resource ids are not compile-time constants, so an if/else chain is
        // used instead of a switch on the selected radio button.
        int avatarResource;
        if (checkedRadioButtonId == R.id.rb_blue) {
            avatarResource = R.drawable.img_blue_mole;
        } else if (checkedRadioButtonId == R.id.rb_orange) {
            avatarResource = R.drawable.img_orange_mole;
        } else if (checkedRadioButtonId == R.id.rb_green) {
            avatarResource = R.drawable.img_green_mole;
        } else if (checkedRadioButtonId == R.id.rb_purple) {
            avatarResource = R.drawable.img_purple_mole;
        } else if (checkedRadioButtonId == R.id.rb_pink) {
            avatarResource = R.drawable.img_pink_mole;
        } else {
            avatarResource = R.drawable.img_grey_mole;
        }

        Drawable avatar = ContextCompat.getDrawable(this, avatarResource);
        Player player = new Player(playerName, avatar, finalScore);
        leaderboardInstance.updateLeaderboard(player);

        startActivity(new Intent(this, LeaderboardActivity.class));
        finish();
    }
}
