public class Song {
    private String title;
    private String artist;
    private int durationSeconds;
    private String mood;
    private String language;

    // Constructor
    public Song(String title, String artist, int durationSeconds, String mood, String language) {
        this.title = title;
        this.artist = artist;
        this.durationSeconds = durationSeconds;
        this.mood = mood;
        this.language = language;
    }

    // Getters
    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public int getDurationSeconds() { return durationSeconds; }
    public String getMood() { return mood; }
    public String getLanguage() { return language; }

    // converts seconds to mm:ss format for display
    public String getFormattedDuration() {
        int minutes = durationSeconds / 60;
        int seconds = durationSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    @Override
    public String toString() {
        return title + " - " + artist + " (" + getFormattedDuration() + ") [" + mood + "] [" + language + "]";
    }
}