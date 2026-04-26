import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;

public class MoodSelectionScreen {
    private Stage stage;
    private SongDatabase database;

    public MoodSelectionScreen(Stage stage, SongDatabase database) {
        this.stage = stage;
        this.database = database;
    }

    public Scene getScene() {

        // ===== TITLE =====
        Text title = new Text("🎵 MoodTunes");
        title.getStyleClass().add("app-title");
        title.setOpacity(0);

        FadeTransition titleFade = new FadeTransition(Duration.millis(900), title);
        titleFade.setFromValue(0);
        titleFade.setToValue(1);
        titleFade.play();

        TranslateTransition titleSlide = new TranslateTransition(Duration.millis(800), title);
        titleSlide.setFromY(-25);
        titleSlide.setToY(0);
        titleSlide.play();

        Text subtitle = new Text("Your mood. Your music.");
        subtitle.getStyleClass().add("app-subtitle");
        subtitle.setOpacity(0);
        FadeTransition subtitleFade = new FadeTransition(Duration.millis(900), subtitle);
        subtitleFade.setFromValue(0);
        subtitleFade.setToValue(1);
        subtitleFade.setDelay(Duration.millis(300));
        subtitleFade.play();

        // ===== MOOD BUTTONS =====
        Text moodLabel = new Text("How are you feeling?");
        moodLabel.getStyleClass().add("section-label");

        ToggleGroup moodGroup = new ToggleGroup();

        // emoji on top, label below
        String[][] moods = {
            {"😊", "Happy"},
            {"😢", "Sad"},
            {"🌧️", "Melancholy"},
            {"💕", "Romantic"},
            {"⚡", "Energetic"}
        };

        HBox moodBox = new HBox(12);
        moodBox.setAlignment(Pos.CENTER);

        int delay = 0;
        for (String[] mood : moods) {
            VBox btnContent = new VBox(4);
            btnContent.setAlignment(Pos.CENTER);

            Label emojiLabel = new Label(mood[0]);
            emojiLabel.setStyle("-fx-font-size: 26px;");

            Label moodName = new Label(mood[1]);
            moodName.setStyle("-fx-text-fill: white; -fx-font-size: 13px;");

            btnContent.getChildren().addAll(emojiLabel, moodName);

            ToggleButton btn = new ToggleButton();
            btn.setGraphic(btnContent);
            btn.setToggleGroup(moodGroup);
            btn.getStyleClass().add("mood-button");
            btn.setUserData(mood[1]);

            // appear one by one
            btn.setOpacity(0);
            FadeTransition ft = new FadeTransition(Duration.millis(500), btn);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.setDelay(Duration.millis(500 + delay));
            ft.play();

            TranslateTransition tt = new TranslateTransition(Duration.millis(500), btn);
            tt.setFromY(25);
            tt.setToY(0);
            tt.setDelay(Duration.millis(500 + delay));
            tt.play();

            delay += 100;
            moodBox.getChildren().add(btn);
        }

        // wrap mood in glass panel
        VBox moodPanel = new VBox(12);
        moodPanel.setAlignment(Pos.CENTER);
        moodPanel.getStyleClass().add("glass-panel");
        moodPanel.getChildren().addAll(moodLabel, moodBox);

        // ===== LANGUAGE CHECKBOXES =====
        Text langLabel = new Text("Select Language(s):");
        langLabel.getStyleClass().add("section-label");

        String[] languages = {"English", "Hindi", "Kannada", "Telugu", "Tamil", "Malayalam"};
        HBox langBox = new HBox(14);
        langBox.setAlignment(Pos.CENTER);
        List<CheckBox> langCheckboxes = new ArrayList<>();

        for (String lang : languages) {
            CheckBox cb = new CheckBox(lang);
            cb.getStyleClass().add("lang-checkbox");
            langBox.getChildren().add(cb);
            langCheckboxes.add(cb);
        }

        VBox langPanel = new VBox(12);
        langPanel.setAlignment(Pos.CENTER);
        langPanel.getStyleClass().add("glass-panel");
        langPanel.getChildren().addAll(langLabel, langBox);

        // ===== MINUTES INPUT =====
        Text minLabel = new Text("How many minutes do you want to listen?");
        minLabel.getStyleClass().add("section-label");

        TextField minutesField = new TextField();
        minutesField.setPromptText("e.g. 30");
        minutesField.setMaxWidth(130);
        minutesField.getStyleClass().add("minutes-input");

        VBox minutesPanel = new VBox(12);
        minutesPanel.setAlignment(Pos.CENTER);
        minutesPanel.getStyleClass().add("glass-panel");
        minutesPanel.getChildren().addAll(minLabel, minutesField);

        // ===== ERROR LABEL =====
        Label errorLabel = new Label("");
        errorLabel.getStyleClass().add("error-label");

        // ===== LOADER =====
        ProgressIndicator loader = new ProgressIndicator();
        loader.setMaxSize(38, 38);
        loader.setVisible(false);
        loader.setStyle("-fx-accent: #a78bfa;");

        // ===== GENERATE BUTTON =====
        Button generateBtn = new Button("✨ Generate Playlist");
        generateBtn.getStyleClass().add("generate-button");

        generateBtn.setOnAction(e -> {
            ToggleButton selected = (ToggleButton) moodGroup.getSelectedToggle();
            if (selected == null) {
                errorLabel.setText("⚠ Please select a mood!");
                shakeNode(errorLabel);
                return;
            }

            List<String> selectedLanguages = new ArrayList<>();
            for (CheckBox cb : langCheckboxes) {
                if (cb.isSelected()) selectedLanguages.add(cb.getText());
            }
            if (selectedLanguages.isEmpty()) {
                errorLabel.setText("⚠ Please select at least one language!");
                shakeNode(errorLabel);
                return;
            }

            int minutes;
            try {
                minutes = Integer.parseInt(minutesField.getText().trim());
                if (minutes <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                errorLabel.setText("⚠ Please enter a valid number of minutes!");
                shakeNode(errorLabel);
                return;
            }

            generateBtn.setDisable(true);
            loader.setVisible(true);
            errorLabel.setText("");

            String mood = (String) selected.getUserData();
            final List<String> finalLanguages = selectedLanguages;
            final int finalMinutes = minutes;

            PauseTransition pause = new PauseTransition(Duration.millis(900));
            pause.setOnFinished(event -> {
                PlaylistGenerator generator = new PlaylistGenerator(database);
                List<Song> playlist = generator.generatePlaylist(mood, finalLanguages, finalMinutes);
                PlaylistScreen playlistScreen = new PlaylistScreen(stage, playlist,
                        generator, mood, finalLanguages, finalMinutes, database);
                Main.switchScene(stage, playlistScreen.getScene());
            });
            pause.play();
        });

        // ===== FAVOURITES BUTTON =====
        Button favsBtn = new Button("♥ My Favourites");
        favsBtn.getStyleClass().add("secondary-button");
        favsBtn.setOnAction(e -> {
            FavouritesScreen favsScreen = new FavouritesScreen(stage, database);
            Main.switchScene(stage, favsScreen.getScene());
        });

        HBox bottomBtns = new HBox(15);
        bottomBtns.setAlignment(Pos.CENTER);
        bottomBtns.getChildren().addAll(generateBtn, favsBtn);

        // ===== ROOT LAYOUT =====
        VBox root = new VBox(18);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(35, 50, 35, 50));
        root.getStyleClass().add("root");
        root.getChildren().addAll(
                title, subtitle,
                moodPanel,
                langPanel,
                minutesPanel,
                errorLabel, loader,
                bottomBtns
        );

        Scene scene = new Scene(root, 820, 620);
        scene.getStylesheets().add(getClass().getResource("resources/style.css").toExternalForm());
        return scene;
    }

    private void shakeNode(javafx.scene.Node node) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(70), node);
        shake.setFromX(0);
        shake.setByX(10);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.play();
    }
}