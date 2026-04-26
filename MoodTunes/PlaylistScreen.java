import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.*;

public class PlaylistScreen {
    private Stage stage;
    private List<Song> playlist;
    private PlaylistGenerator generator;
    private String mood;
    private List<String> languages;
    private int minutes;
    private SongDatabase database;
    private Timeline timer;
    private int remainingSeconds;

    public PlaylistScreen(Stage stage, List<Song> playlist, PlaylistGenerator generator,
                          String mood, List<String> languages, int minutes, SongDatabase database) {
        this.stage = stage;
        this.playlist = playlist;
        this.generator = generator;
        this.mood = mood;
        this.languages = languages;
        this.minutes = minutes;
        this.database = database;
        this.remainingSeconds = minutes * 60;
    }

    public Scene getScene() {
        // title
        Text title = new Text("🎵 Your Playlist");
        title.getStyleClass().add("playlist-title");

        FadeTransition titleFade = new FadeTransition(Duration.millis(600), title);
        titleFade.setFromValue(0);
        titleFade.setToValue(1);
        titleFade.play();

        // mood + language info
        Text infoText = new Text("Mood: " + mood + "  |  Languages: " +
                String.join(", ", languages) + "  |  ~" + minutes + " mins");
        infoText.getStyleClass().add("info-text");

        // total duration
        int totalSeconds = playlist.stream().mapToInt(Song::getDurationSeconds).sum();
        Text durationText = new Text("Total: " + generator.formatDuration(totalSeconds) +
                "  |  " + playlist.size() + " songs");
        durationText.getStyleClass().add("duration-text");

        // timer
        Text timerLabel = new Text("⏱ Time Remaining: " + generator.formatDuration(remainingSeconds));
        timerLabel.getStyleClass().add("timer-label");

        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (remainingSeconds > 0) {
                remainingSeconds--;
                timerLabel.setText("⏱ Time Remaining: " + generator.formatDuration(remainingSeconds));
            } else {
                timerLabel.setText("⏱ Playlist Complete! 🎉");
                timer.stop();
            }
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();

        // sort controls
        Text sortLabel = new Text("Sort by:");
        sortLabel.getStyleClass().add("info-text");

        Button sortTitleBtn = new Button("Title ↕");
        Button sortArtistBtn = new Button("Artist ↕");
        Button sortDurationBtn = new Button("Duration ↕");

        sortTitleBtn.getStyleClass().add("secondary-button");
        sortArtistBtn.getStyleClass().add("secondary-button");
        sortDurationBtn.getStyleClass().add("secondary-button");

        HBox sortBox = new HBox(10);
        sortBox.setAlignment(Pos.CENTER);
        sortBox.getChildren().addAll(sortLabel, sortTitleBtn, sortArtistBtn, sortDurationBtn);

        // song list container
        VBox songList = new VBox(8);
        songList.setPadding(new Insets(10));

        // method to build song list
        buildSongList(songList);

        // sort button actions
        sortTitleBtn.setOnAction(e -> {
            playlist.sort(Comparator.comparing(Song::getTitle));
            buildSongList(songList);
        });
        sortArtistBtn.setOnAction(e -> {
            playlist.sort(Comparator.comparing(Song::getArtist));
            buildSongList(songList);
        });
        sortDurationBtn.setOnAction(e -> {
            playlist.sort(Comparator.comparingInt(Song::getDurationSeconds));
            buildSongList(songList);
        });

        // scrollable list
        ScrollPane scrollPane = new ScrollPane(songList);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("scroll-pane");
        scrollPane.setPrefHeight(320);
        scrollPane.setStyle("-fx-background: rgba(20, 10, 50, 0.6); -fx-background-color: rgba(20, 10, 50, 0.6);");
        // bottom buttons
        Button shuffleBtn = new Button("🔀 Regenerate");
        shuffleBtn.getStyleClass().add("secondary-button");
        shuffleBtn.setOnAction(e -> {
            stopTimer();
            List<Song> newPlaylist = generator.generatePlaylist(mood, languages, minutes);
            PlaylistScreen newScreen = new PlaylistScreen(stage, newPlaylist,
                    generator, mood, languages, minutes, database);
            Main.switchScene(stage, newScreen.getScene());
        });

        Button backBtn = new Button("← Back");
        backBtn.getStyleClass().add("secondary-button");
        backBtn.setOnAction(e -> {
            stopTimer();
            MoodSelectionScreen moodScreen = new MoodSelectionScreen(stage, database);
            Main.switchScene(stage, moodScreen.getScene());
        });

        Button favsBtn = new Button("♥ Favourites");
        favsBtn.getStyleClass().add("secondary-button");
        favsBtn.setOnAction(e -> {
            stopTimer();
            FavouritesScreen favsScreen = new FavouritesScreen(stage, database);
            Main.switchScene(stage, favsScreen.getScene());
        });

        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(backBtn, shuffleBtn, favsBtn);

        // empty state
        if (playlist.isEmpty()) {
            Label emptyLabel = new Label("😔 No songs found! Try different settings.");
            emptyLabel.getStyleClass().add("song-artist");
            songList.getChildren().add(emptyLabel);
        }

        // root layout
        VBox root = new VBox(12);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(30));
        root.getStyleClass().add("root");
        root.getChildren().addAll(
                title, infoText, durationText,
                timerLabel, sortBox,
                scrollPane, buttonBox
        );

        Scene scene = new Scene(root, 800, 620);
        scene.getStylesheets().add(getClass().getResource("resources/style.css").toExternalForm());
        return scene;
    }

    private void buildSongList(VBox songList) {
        songList.getChildren().clear();
        int index = 1;
        for (Song song : playlist) {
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

            // favourite button
            Button favBtn = new Button("♥");
            favBtn.getStyleClass().add("fav-button");
            favBtn.setOnAction(e -> {
                FavouritesManager.addFavourite(song);
                ScaleTransition st = new ScaleTransition(Duration.millis(200), favBtn);
                st.setFromX(1);
                st.setFromY(1);
                st.setToX(1.4);
                st.setToY(1.4);
                st.setAutoReverse(true);
                st.setCycleCount(2);
                st.play();
            });

            // fade in each row
            songRow.setOpacity(0);
            FadeTransition ft = new FadeTransition(Duration.millis(300), songRow);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.setDelay(Duration.millis(index * 50));
            ft.play();

            songRow.getChildren().addAll(numLabel, songInfo, durationLabel, spotifyBtn, favBtn);
            songList.getChildren().add(songRow);
            index++;
        }
    }

    private void stopTimer() {
        if (timer != null) timer.stop();
    }
}