package com.racing;

import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

// Main: program entry point, window and screen switching
public class Main extends Application {

    // fields
    private Scene scene;
    private MenuScreen menu;
    private boolean muteKeyHeld;

    // window setup
    @Override
    public void start(Stage stage) {
        // window size
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        scene = new Scene(new StackPane(), Math.min(1440, screen.getWidth() - 20),
                Math.min(900, screen.getHeight() - 40));
        // load css files
        for (String css : new String[]{"/common.css", "/menu.css", "/race.css"}) {
            scene.getStylesheets().add(Main.class.getResource(css).toExternalForm());
        }

        // mute key
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() != KeyCode.M) return;
            if (!muteKeyHeld) Sound.toggleMute();
            muteKeyHeld = true;
            event.consume();
        });
        scene.addEventFilter(KeyEvent.KEY_RELEASED, event -> {
            if (event.getCode() == KeyCode.M) muteKeyHeld = false;
        });

        // show window
        menu = new MenuScreen(this);
        stage.setTitle("Top-Down Racing");
        stage.setMinWidth(800);
        stage.setMinHeight(560);
        stage.setScene(scene);
        showMenu();
        stage.show();
    }

    // show menu
    public void showMenu() {
        Sound.MENU.play();
        scene.setRoot(menu.getRoot());
    }

    // start race
    public void startRace() {
        Sound.START.play();
        RaceScreen raceScreen = new RaceScreen(this, scene, menu.createRace());
        scene.setRoot(raceScreen.getRoot());
        raceScreen.start();
    }

    // stop sounds on exit
    @Override
    public void stop() {
        Sound.stopAll();
    }

    // main method
    public static void main(String[] args) {
        launch(args);
    }
}
