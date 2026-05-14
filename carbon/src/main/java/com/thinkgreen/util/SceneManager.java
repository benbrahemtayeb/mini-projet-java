package com.thinkgreen.util;
import com.thinkgreen.App;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
public class SceneManager {

    private static Stage stage;
    private static final int WIDTH  = 950;
    private static final int HEIGHT = 680;
    private SceneManager() {}
    public static void init(Stage s) {
        stage = s;
    }
    public static void switchTo(String name) {
        try {
            FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/com/thinkgreen/fxml/" + name + ".fxml")
            );
            Parent root = loader.load();
            Scene scene  = new Scene(root, WIDTH, HEIGHT);
            scene.getStylesheets().add(
                App.class.getResource("/com/thinkgreen/css/style.css").toExternalForm()
            );
            stage.setScene(scene);
        } catch (IOException e) {
            throw new RuntimeException("Impossible de charger la vue : " + name, e);
        }
    }
}
