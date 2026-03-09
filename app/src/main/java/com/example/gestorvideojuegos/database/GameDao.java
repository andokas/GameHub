package com.example.gestorvideojuegos.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.gestorvideojuegos.models.Game;

import java.util.List;

@Dao
public interface GameDao {

    @Insert
    long insertGame(Game game);

    @Update
    void updateGame(Game game);

    @Delete
    void deleteGame(Game game);

    @Query("SELECT * FROM games ORDER BY addedDate DESC")
    List<Game> getAllGames();

    @Query("SELECT * FROM games WHERE status = :status ORDER BY title ASC")
    List<Game> getGamesByStatus(String status);

    @Query("SELECT * FROM games WHERE id = :id")
    Game getGameById(int id);

    @Query("SELECT * FROM games WHERE title LIKE '%' || :query || '%' ORDER BY title ASC")
    List<Game> searchGames(String query);

    @Query("SELECT COUNT(*) FROM games WHERE status = 'COLLECTION'")
    int getCollectionCount();

    @Query("SELECT COUNT(*) FROM games WHERE status = 'BACKLOG'")
    int getBacklogCount();

    @Query("SELECT COUNT(*) FROM games WHERE completed = 1")
    int getCompletedCount();

    @Query("SELECT * FROM games WHERE status = :status ORDER BY title ASC")
    List<Game> getGamesByStatusSortedByTitle(String status);

    @Query("SELECT * FROM games WHERE status = :status ORDER BY rating DESC")
    List<Game> getGamesByStatusSortedByRating(String status);

    @Query("DELETE FROM games WHERE id = :id")
    void deleteGameById(int id);
}
