import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;


public class SongDatabase 
{
    private List<Song> songs = new ArrayList<>();

    public SongDatabase(String filePath) {
        loadSongs(filePath);
    }

    private void loadSongs(String filePath) {
        JSONParser parser = new JSONParser();
        try {
            JSONObject root = (JSONObject) parser.parse(new FileReader(filePath));
            JSONArray songArray = (JSONArray) root.get("songs");

            for (Object obj : songArray) {
                JSONObject s = (JSONObject) obj;
                String title = (String) s.get("title");
                String artist = (String) s.get("artist");
                int duration = ((Long) s.get("durationSeconds")).intValue();
                String mood = (String) s.get("mood");
                String language = (String) s.get("language");

                songs.add(new Song(title, artist, duration, mood, language));
            }

            System.out.println("Loaded " + songs.size() + " songs.");

        } catch (Exception e) {
            System.out.println("Error loading songs: " + e.getMessage());
        }
    }

    public List<Song> getSongs() {
        return songs;
    }

    // filter by mood AND selected languages
    public List<Song> getFilteredSongs(String mood, List<String> languages) {
        List<Song> filtered = new ArrayList<>();
        for (Song song : songs) {
            if (song.getMood().equalsIgnoreCase(mood) &&
                languages.stream().anyMatch(l -> l.equalsIgnoreCase(song.getLanguage()))) {
                filtered.add(song);
            }
        }
        return filtered;
    }
}
