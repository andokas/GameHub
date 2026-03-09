package com.example.gestorvideojuegos.utils;

import android.content.Context;

import com.example.gestorvideojuegos.models.Game;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FileHelper {

    private static final String EXPORT_FILENAME = "gamevault_export.txt";
    private static final String SEPARATOR = "---";

    public static File getExportFile(Context context) {
        return new File(context.getFilesDir(), EXPORT_FILENAME);
    }

    /**
     * Exports the list of games to a text file in internal storage.
     * @return number of games exported, or -1 on error
     */
    public static int exportGamesToFile(Context context, List<Game> games) {
        File file = getExportFile(context);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, false))) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            writer.write("GameHub Export - " + sdf.format(new Date()));
            writer.newLine();
            writer.write("Total games: " + games.size());
            writer.newLine();
            writer.write(SEPARATOR);
            writer.newLine();

            for (Game game : games) {
                writer.write("TITLE: " + game.getTitle());
                writer.newLine();
                writer.write("STATUS: " + game.getStatus());
                writer.newLine();
                writer.write("PLATFORM: " + game.getPlatform());
                writer.newLine();
                writer.write("GENRE: " + game.getGenre());
                writer.newLine();
                writer.write("DEVELOPER: " + game.getDeveloper());
                writer.newLine();
                writer.write("YEAR: " + game.getReleaseYear());
                writer.newLine();
                writer.write("RATING: " + game.getRating());
                writer.newLine();
                writer.write("COMPLETED: " + (game.isCompleted() ? "Yes" : "No"));
                writer.newLine();
                if (game.getNotes() != null && !game.getNotes().isEmpty()) {
                    writer.write("NOTES: " + game.getNotes());
                    writer.newLine();
                }
                writer.write(SEPARATOR);
                writer.newLine();
            }
            return games.size();
        } catch (IOException e) {
            e.printStackTrace();
            return -1;
        }
    }

    /**
     * Reads the exported file and returns its content as a string.
     */
    public static String readExportFile(Context context) {
        File file = getExportFile(context);
        if (!file.exists()) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return sb.toString();
    }

    /**
     * Checks if export file exists.
     */
    public static boolean exportFileExists(Context context) {
        return getExportFile(context).exists();
    }
}
