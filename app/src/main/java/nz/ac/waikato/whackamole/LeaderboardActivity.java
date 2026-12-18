package nz.ac.waikato.whackamole;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/**
 * Displays the five highest scores, highest first.
 *
 * <p>The supplied layout contains five fixed score rows. Each row is made
 * visible only when a matching player exists, so a new session starts with
 * an empty leaderboard rather than five blank placeholders.</p>
 */
public class LeaderboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        int[] rowIds = {
                R.id.row_leaderboard_1, R.id.row_leaderboard_2,
                R.id.row_leaderboard_3, R.id.row_leaderboard_4,
                R.id.row_leaderboard_5
        };
        int[] avatarIds = {
                R.id.iv_leaderboard_avatar1, R.id.iv_leaderboard_avatar2,
                R.id.iv_leaderboard_avatar3, R.id.iv_leaderboard_avatar4,
                R.id.iv_leaderboard_avatar5
        };
        int[] nameIds = {
                R.id.tv_leaderboard_name1, R.id.tv_leaderboard_name2,
                R.id.tv_leaderboard_name3, R.id.tv_leaderboard_name4,
                R.id.tv_leaderboard_name5
        };
        int[] scoreIds = {
                R.id.tv_leaderboard_score1, R.id.tv_leaderboard_score2,
                R.id.tv_leaderboard_score3, R.id.tv_leaderboard_score4,
                R.id.tv_leaderboard_score5
        };

        ArrayList<Player> leaderboard =
                Leaderboard.getInstance().getLeaderboard();

        for (int i = 0; i < rowIds.length; i++) {
            View row = findViewById(rowIds[i]);
            if (i >= leaderboard.size()) {
                row.setVisibility(View.GONE);
                continue;
            }

            Player player = leaderboard.get(i);
            ImageView avatar = findViewById(avatarIds[i]);
            TextView name = findViewById(nameIds[i]);
            TextView score = findViewById(scoreIds[i]);

            Drawable avatarDrawable = player.getPlayerAvatar();
            avatar.setImageDrawable(avatarDrawable);
            name.setText(getString(R.string.leaderboard_entry,
                    player.getPlayerName()));
            score.setText(String.valueOf(player.getPlayerScore()));
        }
    }
}
