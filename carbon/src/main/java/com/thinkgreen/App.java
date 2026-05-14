package com.thinkgreen;

import com.thinkgreen.util.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        stage.setTitle("ThinkGreen – Calculatrice Empreinte Carbone");
        stage.setResizable(false);
        SceneManager.init(stage);
        SceneManager.switchTo("login");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
