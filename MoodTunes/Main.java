import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        // load song database
        SongDatabase database = new SongDatabase("resources/songs.json");

        // show mood selection screen first
        MoodSelectionScreen moodScreen = new MoodSelectionScreen(stage, database);
        Scene scene = moodScreen.getScene();

        // fade in on launch
        FadeTransition fadeIn = new FadeTransition(Duration.millis(800), scene.getRoot());
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        stage.setScene(scene);
        stage.setTitle("MoodTunes 🎵");
        stage.setResizable(false);
        stage.show();

        fadeIn.play();
    }

    // helper method to transition between scenes smoothly
    public static void switchScene(Stage stage, Scene newScene) {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), stage.getScene().getRoot());
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> {
            stage.setScene(newScene);
            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), newScene.getRoot());
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            fadeIn.play();
        });
        fadeOut.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}