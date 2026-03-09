package com.example.gestorvideojuegos.activities;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.gestorvideojuegos.R;
import com.example.gestorvideojuegos.database.AppDatabase;
import com.example.gestorvideojuegos.models.Game;
import com.example.gestorvideojuegos.utils.LocaleHelper;
import com.example.gestorvideojuegos.utils.NotificationHelper;

public class GameDetailActivity extends AppCompatActivity {

    private AppDatabase db;
    private Game game;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.wrap(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = AppDatabase.getInstance(this);

        int gameId = getIntent().getIntExtra("game_id", -1);
        if (gameId == -1) { finish(); return; }

        game = db.gameDao().getGameById(gameId);
        if (game == null) { finish(); return; }

        populateViews();
    }

    private void populateViews() {
        if (getSupportActionBar() != null) getSupportActionBar().setTitle(game.getTitle());

        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvPlatform = findViewById(R.id.tvDetailPlatform);
        TextView tvGenre = findViewById(R.id.tvDetailGenre);
        TextView tvDeveloper = findViewById(R.id.tvDetailDeveloper);
        TextView tvYear = findViewById(R.id.tvDetailYear);
        TextView tvStatus = findViewById(R.id.tvDetailStatus);
        TextView tvNotes = findViewById(R.id.tvDetailNotes);
        RatingBar ratingBar = findViewById(R.id.ratingBarDetail);
        CheckBox cbCompleted = findViewById(R.id.cbDetailCompleted);
        Button btnEdit = findViewById(R.id.btnDetailEdit);
        Button btnShare = findViewById(R.id.btnDetailShare);
        Button btnDelete = findViewById(R.id.btnDetailDelete);
        Button btnSearchWeb = findViewById(R.id.btnSearchWeb);

        tvTitle.setText(game.getTitle());
        tvPlatform.setText(game.getPlatform());
        tvGenre.setText(game.getGenre());
        tvDeveloper.setText(game.getDeveloper());
        tvYear.setText(String.valueOf(game.getReleaseYear()));
        tvStatus.setText(Game.STATUS_COLLECTION.equals(game.getStatus()) ?
                getString(R.string.status_collection) : getString(R.string.status_backlog));
        tvNotes.setText(game.getNotes() != null ? game.getNotes() : "");
        ratingBar.setRating(game.getRating() / 2f);
        cbCompleted.setChecked(game.isCompleted());

        cbCompleted.setOnCheckedChangeListener((btn, isChecked) -> {
            game.setCompleted(isChecked);
            db.gameDao().updateGame(game);
            if (isChecked) {
                NotificationHelper.sendGameCompletedNotification(this, game.getTitle());
                Toast.makeText(this, R.string.game_completed_toast, Toast.LENGTH_SHORT).show();
            }
        });

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditGameActivity.class);
            intent.putExtra("game_id", game.getId());
            startActivity(intent);
            finish();
        });

        // Implicit intent: share
        btnShare.setOnClickListener(v -> {
            String text = getString(R.string.share_text, game.getTitle(), game.getPlatform(), game.getRating());
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, text);
            startActivity(Intent.createChooser(shareIntent, getString(R.string.share_via)));
        });

        // Implicit intent: search web
        btnSearchWeb.setOnClickListener(v -> {
            String query = Uri.encode(game.getTitle() + " " + game.getPlatform() + " game");
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/search?q=" + query)));
        });

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.delete_title)
                    .setMessage(getString(R.string.delete_message, game.getTitle()))
                    .setPositiveButton(R.string.delete_yes, (d, w) -> {
                        db.gameDao().deleteGame(game);
                        finish();
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
