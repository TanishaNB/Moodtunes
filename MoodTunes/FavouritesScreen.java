import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.List;

public class FavouritesScreen {
    private Stage stage;
    private SongDatabase database;

    public FavouritesScreen(Stage stage, SongDatabase database) {
        this.stage = stage;
        this.database = database;
    }

    public Scene getScene() {
        // title
        Text title = new Text("♥ My Favourites");
        title.getStyleClass().add("playlist-title");

        FadeTransition titleFade = new FadeTransition(Duration.millis(600), title);
        titleFade.setFromValue(0);
        titleFade.setToValue(1);
        titleFade.play();

        List<Song> favourites = FavouritesManager.getFavourites();

        // total duration
        int totalSeconds = favourites.stream().mapToInt(Song::getDurationSeconds).sum();
        Text durationText = new Text(favourites.size() + " songs  |  Total: " +
                (favourites.isEmpty() ? "0m 0s" : formatDuration(totalSeconds)));
        durationText.getStyleClass().add("duration-text");

        // song list
        VBox songList = new VBox(8);
        songList.setPadding(new Insets(10));

        if (favourites.isEmpty()) {
            Label emptyLabel = new Label("😔 No favourites yet! Hit ♥ on any song to save it.");
            emptyLabel.getStyleClass().add("song-artist");
            emptyLabel.setPadding(new Insets(30));
            songList.getChildren().add(emptyLabel);
        } else {
            int index = 1;
            for (Song song : favourites) {
                HBox songRow = new HBox(15);
                songRow.setAlignment(Pos.CENTER_LEFT);
                songRow.getStyleClass().add("song-row");

                Label numLabel = new Label(index + ".");
                numLabel.setStyle("-fx-text-fill: #aaaaaa; -fx-font-size: 13px; -fx-min-width: 25;");

                VBox songInfo = new VBox(3);
                Label titleLabel = new Label(song.getTitle());
                titleLabel.getStyleClass().add("song-title");
                Label artistLabel = new Label(song.getArtist() + " • " + song.getLanguage());
                artistLabel.getStyleClass().add("song-artist");
                songInfo.getChildren().addAll(titleLabel, artistLabel);
                HBox.setHgrow(songInfo, Priority.ALWAYS);

                Label durationLabel = new Label(song.getFormattedDuration());
                durationLabel.getStyleClass().add("song-duration");

                // spotify button
                Button spotifyBtn = new Button("▶");
                spotifyBtn.getStyleClass().add("spotify-button");
                spotifyBtn.setOnAction(e -> {
                    String query = song.getTitle() + " " + song.getArtist();
                    String url = "https://open.spotify.com/search/" +
                            query.replace(" ", "%20");
                    try {
                        java.awt.Desktop.getDesktop().browse(new java.net.URI(url));
                    } catch (Exception ex) {
                        System.out.println("Could not open Spotify: " + ex.getMessage());
                    }
                });

                // remove button
                Button removeBtn = new Button("✕");
                removeBtn.setStyle("-fx-background-color: #ff4444; -fx-text-fill: white; " +
                        "-fx-background-radius: 50; -fx-font-size: 12px; " +
                        "-fx-min-width: 30; -fx-min-height: 30; -fx-cursor: hand;");
                removeBtn.setOnAction(e -> {
                    FavouritesManager.removeFavourite(song);
                    FadeTransition ft = new FadeTransition(Duration.millis(300), songRow);
                    ft.setFromValue(1);
                    ft.setToValue(0);
                    ft.setOnFinished(ev -> {
                        FavouritesScreen newScreen = new FavouritesScreen(stage, database);
                        stage.setScene(newScreen.getScene());
                    });
                    ft.play();
                });

                // fade in row
                songRow.setOpacity(0);
                FadeTransition ft = new FadeTransition(Duration.millis(300), songRow);
                ft.setFromValue(0);
                ft.setToValue(1);
                ft.setDelay(Duration.millis(index * 50));
                ft.play();

                songRow.getChildren().addAll(numLabel, songInfo, durationLabel, spotifyBtn, removeBtn);
                songList.getChildren().add(songRow);
                index++;
            }
        }

        // scroll
        ScrollPane scrollPane = new ScrollPane(songList);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("scroll-pane");
        scrollPane.setPrefHeight(380);

        // clear all button
        Button clearBtn = new Button("🗑 Clear All");
        clearBtn.getStyleClass().add("secondary-button");
        clearBtn.setOnAction(e -> {
            FavouritesManager.clearFavourites();
            FavouritesScreen newScreen = new FavouritesScreen(stage, database);
            Main.switchScene(stage, newScreen.getScene());
        });

        // back button
        Button backBtn = new Button("← Back");
        backBtn.getStyleClass().add("secondary-button");
        backBtn.setOnAction(e -> {
            MoodSelectionScreen moodScreen = new MoodSelectionScreen(stage, database);
            Main.switchScene(stage, moodScreen.getScene());
        });

        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(backBtn, clearBtn);

        // root layout
        VBox root = new VBox(15);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(30));
        root.getStyleClass().add("root");
        root.getChildren().addAll(title, durationText, scrollPane, buttonBox);

        Scene scene = new Scene(root, 800, 600);
        scene.getStylesheets().add(getClass().getResource("resources/style.css").toExternalForm());
        return scene;
    }

    private String formatDuration(int totalSeconds) {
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