package com.example.gestorvideojuegos.activities;

import androidx.annotation.NonNull;
import android.content.Context;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.gestorvideojuegos.R;
import com.example.gestorvideojuegos.database.AppDatabase;
import com.example.gestorvideojuegos.models.Game;
import com.example.gestorvideojuegos.utils.LocaleHelper;
import com.example.gestorvideojuegos.utils.NotificationHelper;

public class AddEditGameActivity extends AppCompatActivity {

    private EditText etTitle, etGenre, etPlatform, etDeveloper, etYear, etNotes;
    private RatingBar ratingBar;
    private Spinner spinnerStatus;
    private CheckBox cbCompleted;
    private AppDatabase db;
    private Game existingGame = null;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.wrap(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_game);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = AppDatabase.getInstance(this);

        etTitle = findViewById(R.id.etTitle);
        etGenre = findViewById(R.id.etGenre);
        etPlatform = findViewById(R.id.etPlatform);
        etDeveloper = findViewById(R.id.etDeveloper);
        etYear = findViewById(R.id.etYear);
        etNotes = findViewById(R.id.etNotes);
        ratingBar = findViewById(R.id.ratingBarEdit);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        cbCompleted = findViewById(R.id.cbCompleted);
        Button btnSave = findViewById(R.id.btnSave);

        // Setup status spinner
        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(
                this, R.array.status_options, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);

        // Check if editing
        int gameId = getIntent().getIntExtra("game_id", -1);
        if (gameId != -1) {
            existingGame = db.gameDao().getGameById(gameId);
            populateFields(existingGame);
            if (getSupportActionBar() != null)
                getSupportActionBar().setTitle(R.string.edit_game);
        } else {
            if (getSupportActionBar() != null)
                getSupportActionBar().setTitle(R.string.add_game);
            // Default status from intent
            String defaultStatus = getIntent().getStringExtra("default_status");
            if (Game.STATUS_BACKLOG.equals(defaultStatus)) {
                spinnerStatus.setSelection(1);
            }
        }

        btnSave.setOnClickListener(v -> saveGame());
    }

    private void populateFields(Game game) {
        etTitle.setText(game.getTitle());
        etGenre.setText(game.getGenre());
        etPlatform.setText(game.getPlatform());
        etDeveloper.setText(game.getDeveloper());
        etYear.setText(String.valueOf(game.getReleaseYear()));
        etNotes.setText(game.getNotes());
        ratingBar.setRating(game.getRating() / 2f);
        cbCompleted.setChecked(game.isCompleted());
        spinnerStatus.setSelection(Game.STATUS_BACKLOG.equals(game.getStatus()) ? 1 : 0);
    }

    private void saveGame() {
        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) {
            etTitle.setError(getString(R.string.error_title_required));
            return;
        }

        String genre = etGenre.getText().toString().trim();
        String platform = etPlatform.getText().toString().trim();
        String developer = etDeveloper.getText().toString().trim();
        String yearStr = etYear.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();
        float rating = ratingBar.getRating() * 2f;
        boolean completed = cbCompleted.isChecked();
        String status = spinnerStatus.getSelectedItemPosition() == 0 ?
                Game.STATUS_COLLECTION : Game.STATUS_BACKLOG;

        int year = 0;
        if (!yearStr.isEmpty()) {
            try { year = Integer.parseInt(yearStr); } catch (NumberFormatException ignored) {}
        }

        if (existingGame == null) {
            Game newGame = new Game(title, genre, platform, developer, year, rating, status, notes, completed);
            db.gameDao().insertGame(newGame);
            NotificationHelper.sendGameAddedNotification(this, title, status);
            Toast.makeText(this, R.string.game_added, Toast.LENGTH_SHORT).show();
        } else {
            existingGame.setTitle(title);
            existingGame.setGenre(genre);
            existingGame.setPlatform(platform);
            existingGame.setDeveloper(developer);
            existingGame.setReleaseYear(year);
            existingGame.setRating(rating);
            existingGame.setNotes(notes);
            existingGame.setCompleted(completed);
            existingGame.setStatus(status);
            db.gameDao().updateGame(existingGame);
            Toast.makeText(this, R.string.game_updated, Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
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
