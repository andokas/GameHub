package com.example.gestorvideojuegos.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestorvideojuegos.R;
import com.example.gestorvideojuegos.activities.AddEditGameActivity;
import com.example.gestorvideojuegos.activities.GameDetailActivity;
import com.example.gestorvideojuegos.activities.MainActivity;
import com.example.gestorvideojuegos.adapters.GameAdapter;
import com.example.gestorvideojuegos.database.AppDatabase;
import com.example.gestorvideojuegos.models.Game;
import com.example.gestorvideojuegos.utils.NotificationHelper;

import java.util.List;

public class BacklogFragment extends Fragment {

    private RecyclerView recyclerView;
    private GameAdapter adapter;
    private AppDatabase db;
    private TextView tvEmpty;
    private EditText etSearch;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_game_list, container, false);

        db = AppDatabase.getInstance(requireContext());
        recyclerView = view.findViewById(R.id.recyclerView);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        etSearch = view.findViewById(R.id.etSearch);

        setupRecyclerView();
        setupSearch();
        loadGames();

        return view;
    }

    private void setupRecyclerView() {
        boolean isLandscape = getResources().getBoolean(R.bool.is_landscape);
        if (isLandscape) {
            recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        } else {
            recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        }

        adapter = new GameAdapter(requireContext(), null);
        recyclerView.setAdapter(adapter);

        adapter.setOnGameClickListener(new GameAdapter.OnGameClickListener() {
            @Override
            public void onGameClick(Game game) {
                // Check if we're in dual-pane mode (landscape or tablet)
                if (getActivity() instanceof MainActivity) {
                    MainActivity mainActivity = (MainActivity) getActivity();
                    if (mainActivity.isDualPane()) {
                        // Show detail in right panel
                        mainActivity.showGameInDetailPane(game.getId());
                    } else {
                        // Open detail activity
                        Intent intent = new Intent(requireContext(), GameDetailActivity.class);
                        intent.putExtra("game_id", game.getId());
                        startActivity(intent);
                        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    }
                }
            }

            @Override
            public void onGameLongClick(Game game) {
                showGameOptionsDialog(game);
            }
        });
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterGames(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void filterGames(String query) {
        List<Game> filtered;
        if (query.isEmpty()) {
            filtered = db.gameDao().getGamesByStatus(Game.STATUS_BACKLOG);
        } else {
            filtered = db.gameDao().searchGames(query);
            filtered.removeIf(g -> !Game.STATUS_BACKLOG.equals(g.getStatus()));
        }
        adapter.updateGames(filtered);
        setEmptyStateVisibility(filtered.isEmpty());
    }

    private void loadGames() {
        List<Game> games = db.gameDao().getGamesByStatus(Game.STATUS_BACKLOG);
        adapter.updateGames(games);
        setEmptyStateVisibility(games.isEmpty());
    }

    private void setEmptyStateVisibility(boolean isEmpty) {
        if (isEmpty && tvEmpty.getVisibility() != View.VISIBLE) {
            tvEmpty.setVisibility(View.VISIBLE);
            android.view.animation.Animation fadeIn = android.view.animation.AnimationUtils.loadAnimation(requireContext(), R.anim.fade_in);
            tvEmpty.startAnimation(fadeIn);
        } else if (!isEmpty) {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    private void showGameOptionsDialog(Game game) {
        String[] options = {
                getString(R.string.option_edit),
                getString(R.string.option_search_web),
                getString(R.string.option_mark_playing),
                getString(R.string.option_move_collection),
                getString(R.string.option_delete)
        };

        new AlertDialog.Builder(requireContext())
                .setTitle(game.getTitle())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: editGame(game); break;
                        case 1: searchOnWeb(game); break;
                        case 2: markAsCompleted(game); break;
                        case 3: moveToCollection(game); break;
                        case 4: confirmDelete(game); break;
                    }
                })
                .show();
    }

    private void editGame(Game game) {
        Intent intent = new Intent(requireContext(), AddEditGameActivity.class);
        intent.putExtra("game_id", game.getId());
        startActivity(intent);
        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    private void searchOnWeb(Game game) {
        String query = Uri.encode(game.getTitle() + " videojuego review");
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + query));
        startActivity(intent);
    }

    private void markAsCompleted(Game game) {
        game.setCompleted(true);
        game.setStatus(Game.STATUS_COLLECTION);
        db.gameDao().updateGame(game);
        NotificationHelper.sendGameCompletedNotification(requireContext(), game.getTitle());
        loadGames();
    }

    private void moveToCollection(Game game) {
        game.setStatus(Game.STATUS_COLLECTION);
        db.gameDao().updateGame(game);
        loadGames();
    }

    private void confirmDelete(Game game) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, game.getTitle()))
                .setPositiveButton(R.string.delete_yes, (d, w) -> {
                    db.gameDao().deleteGame(game);
                    loadGames();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadGames();
    }
}
