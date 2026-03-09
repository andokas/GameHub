package com.example.gestorvideojuegos.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.gestorvideojuegos.R;
import com.example.gestorvideojuegos.database.AppDatabase;

public class StatsFragment extends Fragment {

    private AppDatabase db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stats, container, false);
        db = AppDatabase.getInstance(requireContext());

        TextView tvCollection = view.findViewById(R.id.tvStatCollection);
        TextView tvBacklog = view.findViewById(R.id.tvStatBacklog);
        TextView tvCompleted = view.findViewById(R.id.tvStatCompleted);
        TextView tvTotal = view.findViewById(R.id.tvStatTotal);

        int collection = db.gameDao().getCollectionCount();
        int backlog = db.gameDao().getBacklogCount();
        int completed = db.gameDao().getCompletedCount();
        int total = collection + backlog;

        tvCollection.setText(getString(R.string.stat_collection, collection));
        tvBacklog.setText(getString(R.string.stat_backlog, backlog));
        tvCompleted.setText(getString(R.string.stat_completed, completed));
        tvTotal.setText(getString(R.string.stat_total, total));

        return view;
    }
}
