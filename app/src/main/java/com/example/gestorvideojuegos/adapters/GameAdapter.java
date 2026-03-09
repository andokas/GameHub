package com.example.gestorvideojuegos.adapters;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestorvideojuegos.R;
import com.example.gestorvideojuegos.models.Game;

import java.util.ArrayList;
import java.util.List;

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.GameViewHolder> {

    private List<Game> games;
    private final Context context;
    private OnGameClickListener listener;
    private boolean showRating = true;
    private boolean showDeveloper = true;
    private int lastPosition = -1;

    public interface OnGameClickListener {
        void onGameClick(Game game);
        void onGameLongClick(Game game);
    }

    public GameAdapter(Context context, List<Game> games) {
        this.context = context;
        this.games = games != null ? games : new ArrayList<>();
        loadPreferences();
    }

    private void loadPreferences() {
        SharedPreferences prefs = context.getSharedPreferences("gamevault_prefs", Context.MODE_PRIVATE);
        showRating = prefs.getBoolean("pref_show_rating", true);
        showDeveloper = prefs.getBoolean("pref_show_developer", true);
    }

    public void setOnGameClickListener(OnGameClickListener listener) {
        this.listener = listener;
    }

    public void updateGames(List<Game> newGames) {
        this.games = newGames != null ? newGames : new ArrayList<>();
        loadPreferences();
        lastPosition = -1; // Reset animation
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_game, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        Game game = games.get(position);

        holder.tvTitle.setText(game.getTitle());
        holder.tvPlatform.setText(game.getPlatform());
        holder.tvGenre.setText(game.getGenre());
        holder.tvYear.setText(String.valueOf(game.getReleaseYear()));

        if (showDeveloper && game.getDeveloper() != null && !game.getDeveloper().isEmpty()) {
            holder.tvDeveloper.setVisibility(View.VISIBLE);
            holder.tvDeveloper.setText(game.getDeveloper());
        } else {
            holder.tvDeveloper.setVisibility(View.GONE);
        }

        if (showRating) {
            holder.ratingBar.setVisibility(View.VISIBLE);
            holder.ratingBar.setRating(game.getRating() / 2f); // RatingBar uses 0-5
        } else {
            holder.ratingBar.setVisibility(View.GONE);
        }

        // Completed badge
        if (game.isCompleted()) {
            holder.ivCompleted.setVisibility(View.VISIBLE);
        } else {
            holder.ivCompleted.setVisibility(View.GONE);
        }

        // Status color indicator
        if (Game.STATUS_COLLECTION.equals(game.getStatus())) {
            holder.viewStatusIndicator.setBackgroundResource(R.color.collection_color);
        } else {
            holder.viewStatusIndicator.setBackgroundResource(R.color.backlog_color);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onGameClick(game);
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onGameLongClick(game);
            return true;
        });

        // Animate item
        setAnimation(holder.itemView, position);
    }

    private void setAnimation(View viewToAnimate, int position) {
        if (position > lastPosition) {
            Animation animation = AnimationUtils.loadAnimation(context, R.anim.item_animation_fall_down);
            viewToAnimate.startAnimation(animation);
            lastPosition = position;
        }
    }

    @Override
    public int getItemCount() {
        return games.size();
    }

    public static class GameViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvTitle, tvPlatform, tvGenre, tvYear, tvDeveloper;
        RatingBar ratingBar;
        ImageView ivCompleted;
        View viewStatusIndicator;

        public GameViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardGame);
            tvTitle = itemView.findViewById(R.id.tvGameTitle);
            tvPlatform = itemView.findViewById(R.id.tvGamePlatform);
            tvGenre = itemView.findViewById(R.id.tvGameGenre);
            tvYear = itemView.findViewById(R.id.tvGameYear);
            tvDeveloper = itemView.findViewById(R.id.tvGameDeveloper);
            ratingBar = itemView.findViewById(R.id.ratingBarGame);
            ivCompleted = itemView.findViewById(R.id.ivCompleted);
            viewStatusIndicator = itemView.findViewById(R.id.viewStatusIndicator);
        }
    }
}
