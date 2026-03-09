package com.example.gestorvideojuegos.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.Context;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.gestorvideojuegos.R;
import com.example.gestorvideojuegos.database.AppDatabase;
import com.example.gestorvideojuegos.fragments.CollectionFragment;
import com.example.gestorvideojuegos.fragments.BacklogFragment;
import com.example.gestorvideojuegos.fragments.StatsFragment;
import com.example.gestorvideojuegos.fragments.GameDetailFragment;
import com.example.gestorvideojuegos.models.Game;
import com.example.gestorvideojuegos.utils.FileHelper;
import com.example.gestorvideojuegos.utils.LocaleHelper;
import com.example.gestorvideojuegos.utils.NotificationHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import java.util.List;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private FloatingActionButton fabAddGame;
    private AppDatabase db;
    private String currentSection = "collection";
    private boolean isDualPane = false;
    private GameDetailFragment detailFragment;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.wrap(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getInstance(this);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        fabAddGame = findViewById(R.id.fabAddGame);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.nav_open, R.string.nav_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        // Check if we're in dual-pane mode (landscape or tablet)
        isDualPane = findViewById(R.id.fragmentDetailContainer) != null;

        if (isDualPane) {
            // Initialize detail fragment for dual-pane mode
            detailFragment = new GameDetailFragment();
            detailFragment.setOnGameDeletedListener(() -> {
                // Refresh current fragment when game is deleted
                Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
                if (current != null) {
                    getSupportFragmentManager().beginTransaction().detach(current).attach(current).commit();
                }
            });
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentDetailContainer, detailFragment)
                    .commit();
        }

        fabAddGame.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditGameActivity.class);
            intent.putExtra("default_status", currentSection.equals("backlog") ?
                    Game.STATUS_BACKLOG : Game.STATUS_COLLECTION);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        // Load default fragment
        if (savedInstanceState == null) {
            loadFragment(new CollectionFragment(), getString(R.string.nav_collection));
            navigationView.setCheckedItem(R.id.nav_collection);
        }

        // Animate FAB entrance
        fabAddGame.postDelayed(() -> {
            android.view.animation.Animation scaleUp = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.scale_up);
            fabAddGame.startAnimation(scaleUp);
        }, 300);

        updateNavHeader();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateNavHeader();
        // Refresh current fragment
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        if (current != null) {
            getSupportFragmentManager().beginTransaction().detach(current).attach(current).commit();
        }
    }

    private void updateNavHeader() {
        View headerView = navigationView.getHeaderView(0);
        if (headerView != null) {
            TextView tvCollection = headerView.findViewById(R.id.tvNavCollectionCount);
            TextView tvBacklog = headerView.findViewById(R.id.tvNavBacklogCount);
            if (tvCollection != null)
                tvCollection.setText(getString(R.string.nav_header_collection, db.gameDao().getCollectionCount()));
            if (tvBacklog != null)
                tvBacklog.setText(getString(R.string.nav_header_backlog, db.gameDao().getBacklogCount()));
        }
    }

    private void loadFragment(Fragment fragment, String title) {
        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(
                        R.anim.slide_in_right,
                        R.anim.slide_out_left,
                        R.anim.slide_in_left,
                        R.anim.slide_out_right
                )
                .replace(R.id.fragmentContainer, fragment)
                .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE)
                .commit();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_collection) {
            currentSection = "collection";
            loadFragment(new CollectionFragment(), getString(R.string.nav_collection));
        } else if (id == R.id.nav_backlog) {
            currentSection = "backlog";
            loadFragment(new BacklogFragment(), getString(R.string.nav_backlog));
        } else if (id == R.id.nav_stats) {
            currentSection = "stats";
            loadFragment(new StatsFragment(), getString(R.string.nav_stats));
        } else if (id == R.id.nav_export) {
            exportGames();
        } else if (id == R.id.nav_language) {
            showLanguageDialog();
        } else if (id == R.id.nav_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        }

        drawerLayout.closeDrawers();
        return true;
    }

    private void exportGames() {
        List<Game> allGames = db.gameDao().getAllGames();
        int count = FileHelper.exportGamesToFile(this, allGames);
        if (count >= 0) {
            NotificationHelper.sendExportNotification(this, count);
            new AlertDialog.Builder(this)
                    .setTitle(R.string.export_success_title)
                    .setMessage(getString(R.string.export_success_message, count))
                    .setPositiveButton(R.string.view, (d, w) -> showExportedFile())
                    .setNegativeButton(R.string.close, null)
                    .show();
        } else {
            Toast.makeText(this, R.string.export_error, Toast.LENGTH_SHORT).show();
        }
    }

    private void showExportedFile() {
        String content = FileHelper.readExportFile(this);
        new AlertDialog.Builder(this)
                .setTitle(R.string.export_file_title)
                .setMessage(content)
                .setPositiveButton(R.string.close, null)
                .show();
    }

    private void showLanguageDialog() {
        String current = LocaleHelper.getLanguage(this);
        int selected = 0;
        if (current.equals(LocaleHelper.LANG_EN)) {
            selected = 1;
        } else if (current.equals(LocaleHelper.LANG_EU)) {
            selected = 2;
        }
        
        String[] languages = {
            getString(R.string.lang_spanish), 
            getString(R.string.lang_english),
            getString(R.string.lang_basque)
        };

        new AlertDialog.Builder(this)
                .setTitle(R.string.select_language)
                .setSingleChoiceItems(languages, selected, (dialog, which) -> {
                    String lang;
                    switch (which) {
                        case 1:
                            lang = LocaleHelper.LANG_EN;
                            break;
                        case 2:
                            lang = LocaleHelper.LANG_EU;
                            break;
                        default:
                            lang = LocaleHelper.LANG_ES;
                            break;
                    }
                    LocaleHelper.setLanguage(this, lang);
                    dialog.dismiss();
                    recreate();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isOpen()) {
            drawerLayout.closeDrawers();
        } else {
            Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
            if (!(current instanceof CollectionFragment)) {
                loadFragment(new CollectionFragment(), getString(R.string.nav_collection));
                navigationView.setCheckedItem(R.id.nav_collection);
                currentSection = "collection";
            } else {
                showExitDialog();
            }
        }
    }

    private void showExitDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.exit_title)
                .setMessage(R.string.exit_message)
                .setPositiveButton(R.string.exit_yes, (d, w) -> finish())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /**
     * Shows game detail in the detail panel (dual-pane mode only)
     * @param gameId ID of the game to show
     */
    public void showGameInDetailPane(int gameId) {
        if (isDualPane && detailFragment != null) {
            detailFragment.showGameDetail(gameId);
        }
    }

    /**
     * Returns true if we're in dual-pane mode (landscape or tablet)
     */
    public boolean isDualPane() {
        return isDualPane;
    }
}
