import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PlaylistGenerator {
    private SongDatabase database;

    public PlaylistGenerator(SongDatabase database) {
        this.database = database;
    }

    public List<Song> generatePlaylist(String mood, List<String> languages, int minutes) {
        int targetSeconds = minutes * 60;

        // get all songs matching mood + languages
        List<Song> pool = database.getFilteredSongs(mood, languages);

        if (pool.isEmpty()) {
            System.out.println("No songs found for this mood and language combination.");
            return new ArrayList<>();
        }

        // shuffle so playlist is different every time
        Collections.shuffle(pool);

        List<Song> playlist = new ArrayList<>();
        int totalSeconds = 0;

        for (Song song : pool) {
            if (totalSeconds + song.getDurationSeconds() <= targetSeconds) {
                playlist.add(song);
                totalSeconds += song.getDurationSeconds();
            }
        }

        // if playlist is empty (all songs too long), just add the first one
        if (playlist.isEmpty()) {
            playlist.add(pool.get(0));
            totalSeconds += pool.get(0).getDurationSeconds();
        }

        System.out.println("Generated playlist with " + playlist.size() + 
                           " songs. Total duration: " + formatDuration(totalSeconds));

        return playlist;
    }

    public String formatDuration(int totalSeconds) {
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;

        if (hours > 0) {
            return String.format("%dh %dm %ds", hours, minutes, seconds);
        } else {
            return String.format("%dm %ds", minutes, seconds);
        }
    }
}