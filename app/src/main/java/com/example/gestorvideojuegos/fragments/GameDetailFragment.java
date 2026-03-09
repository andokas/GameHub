package com.example.gestorvideojuegos.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.gestorvideojuegos.R;
import com.example.gestorvideojuegos.activities.AddEditGameActivity;
import com.example.gestorvideojuegos.database.AppDatabase;
import com.example.gestorvideojuegos.models.Game;
import com.example.gestorvideojuegos.utils.NotificationHelper;

public class GameDetailFragment extends Fragment {

    private AppDatabase db;
    private Game game;
    private LinearLayout emptyStateContainer;
    private LinearLayout gameDetailContainer;
    private OnGameDeletedListener listener;

    public interface OnGameDeletedListener {
        void onGameDeleted();
    }

    public void setOnGameDeletedListener(OnGameDeletedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_game_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = AppDatabase.getInstance(requireContext());

        emptyStateContainer = view.findViewById(R.id.emptyStateContainer);
        gameDetailContainer = view.findViewById(R.id.gameDetailContainer);

        // Initially show empty state
        showEmptyState();
    }

    public void showGameDetail(int gameId) {
        game = db.gameDao().getGameById(gameId);
        if (game == null) {
            showEmptyState();
            return;
        }

        populateViews();
    }

    private void showEmptyState() {
        emptyStateContainer.setVisibility(View.VISIBLE);
        gameDetailContainer.setVisibility(View.GONE);
    }

    private void populateViews() {
        emptyStateContainer.setVisibility(View.GONE);
        gameDetailContainer.setVisibility(View.VISIBLE);

        // Animate the appearance
        android.view.animation.Animation fadeIn = android.view.animation.AnimationUtils.loadAnimation(requireContext(), R.anim.fade_in);
        gameDetailContainer.startAnimation(fadeIn);

        View view = getView();
        if (view == null) return;

        TextView tvTitle = view.findViewById(R.id.tvDetailTitle);
        TextView tvPlatform = view.findViewById(R.id.tvDetailPlatform);
        TextView tvGenre = view.findViewById(R.id.tvDetailGenre);
        TextView tvDeveloper = view.findViewById(R.id.tvDetailDeveloper);
        TextView tvYear = view.findViewById(R.id.tvDetailYear);
        TextView tvStatus = view.findViewById(R.id.tvDetailStatus);
        TextView tvNotes = view.findViewById(R.id.tvDetailNotes);
        RatingBar ratingBar = view.findViewById(R.id.ratingBarDetail);
        CheckBox cbCompleted = view.findViewById(R.id.cbDetailCompleted);
        Button btnEdit = view.findViewById(R.id.btnDetailEdit);
        Button btnShare = view.findViewById(R.id.btnDetailShare);
        Button btnDelete = view.findViewById(R.id.btnDetailDelete);
        Button btnSearchWeb = view.findViewById(R.id.btnSearchWeb);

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
                NotificationHelper.sendGameCompletedNotification(requireContext(), game.getTitle());
                Toast.makeText(requireContext(), R.string.game_completed_toast, Toast.LENGTH_SHORT).show();
            }
        });

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddEditGameActivity.class);
            intent.putExtra("game_id", game.getId());
            startActivity(intent);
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
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.delete_title)
                    .setMessage(getString(R.string.delete_message, game.getTitle()))
                    .setPositiveButton(R.string.delete_yes, (d, w) -> {
                        db.gameDao().deleteGame(game);
                        showEmptyState();
                        if (listener != null) {
                            listener.onGameDeleted();
                        }
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh game data if we have one selected
        if (game != null) {
            showGameDetail(game.getId());
        }
    }
}
