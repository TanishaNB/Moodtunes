import java.util.ArrayList;
import java.util.List;

public class FavouritesManager {
    private static List<Song> favourites = new ArrayList<>();

    public static void addFavourite(Song song) {
        // avoid duplicates
        for (Song s : favourites) {
            if (s.getTitle().equals(song.getTitle()) &&
                s.getArtist().equals(song.getArtist())) {
                return;
            }
        }
        favourites.add(song);
        System.out.println("Added to favourites: " + song.getTitle());
    }

    public static void removeFavourite(Song song) {
        favourites.removeIf(s -> s.getTitle().equals(song.getTitle()) &&
                                  s.getArtist().equals(song.getArtist()));
    }

    public static List<Song> getFavourites() {
        return favourites;
    }

    public static void clearFavourites() {
        favourites.clear();
    }

    public static boolean isFavourite(Song song) {
        for (Song s : favourites) {
            if (s.getTitle().equals(song.getTitle()) &&
                s.getArtist().equals(song.getArtist())) {
                return true;
            }
        }
        return false;
    }
}