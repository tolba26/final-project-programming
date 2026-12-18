package com.racing;

import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Window;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// RaceScreen: game loop, keyboard, drawing and popups of the race
public class RaceScreen {

    // timing constants
    private static final double MAX_PHYSICS_STEP = 1.0 / 60.0;
    private static final double WINNER_POPUP_DELAY = 0.8;

    // fields
    private final Main app;
    private final Scene scene;
    private final Race race;
    private final RaceAudio audio = new RaceAudio();
    private final BorderPane root = new BorderPane();
    private final Group world = new Group();
    private final TrackRenderer trackRenderer;
    private final List<VehicleSprite> sprites = new ArrayList<>();
    private final HudPanel hud;
    private final StackPane pauseOverlay;
    private final StackPane winnerOverlay = new StackPane();

    // keyboard keys
    private final Set<KeyCode> heldKeys = new HashSet<>();
    private final EventHandler<KeyEvent> keyPressed = this::onKeyPressed;
    private final EventHandler<KeyEvent> keyReleased = event -> heldKeys.remove(event.getCode());
    private final ChangeListener<Boolean> focusListener = (obs, before, focused) -> {
        if (!focused) heldKeys.clear();
    };
    private Window window;

    // loop state
    private AnimationTimer gameLoop;
    private double screenTime;
    private boolean paused, winnerShown;
    private double finishedSince = -1;

    // build screen
    public RaceScreen(Main app, Scene scene, Race race) {
        this.app = app;
        this.scene = scene;
        this.race = race;

        // world layers
        trackRenderer = new TrackRenderer(race.getTrack());
        world.getChildren().add(trackRenderer.getNode());
        for (Player player : race.getPlayers()) {
            VehicleSprite sprite = new VehicleSprite(player.getVehicle(), player.getIndex());
            sprites.add(sprite);
            world.getChildren().add(sprite.getNode());
        }
        world.setClip(new Rectangle(Track.WIDTH, Track.HEIGHT));

        // hud and popups
        hud = new HudPanel(race);
        pauseOverlay = overlay(280, label("overlay-title", "PAUSED"),
                button("Resume", this::togglePause), button("Restart", this::restartRace),
                button("Back to Menu", this::backToMenu));
        pauseOverlay.setVisible(false);
        winnerOverlay.setVisible(false);
        StackPane area = new StackPane(new Group(world), hud.getCountdownNode(),
                hud.getMessageLabel(), pauseOverlay, winnerOverlay);
        area.getStyleClass().add("game-area");
        area.setMinSize(0, 0);
        area.widthProperty().addListener((obs, before, after) -> fitWorld(area));
        area.heightProperty().addListener((obs, before, after) -> fitWorld(area));

        // screen layout
        root.setTop(hud.getNode());
        root.setCenter(area);
        root.getStyleClass().add("race-root");
    }

    // getter
    public BorderPane getRoot() { return root; }

    // start game loop
    public void start() {
        // keyboard listeners
        scene.addEventFilter(KeyEvent.KEY_PRESSED, keyPressed);
        scene.addEventFilter(KeyEvent.KEY_RELEASED, keyReleased);
        window = scene.getWindow();
        if (window != null) window.focusedProperty().addListener(focusListener);

        // game loop
        gameLoop = new AnimationTimer() {
            private long lastNanos = -1;

            @Override
            public void handle(long now) {
                if (lastNanos < 0) { lastNanos = now; return; }
                double dt = Math.max(0, (now - lastNanos) / 1_000_000_000.0);
                lastNanos = now;
                onFrame(dt);
            }
        };
        gameLoop.start();
        render();
    }

    // one frame
    private void onFrame(double dt) {
        screenTime += dt;
        if (!paused) {
            // car move
            applyKeys(race.getPlayer(0), KeyCode.W, KeyCode.S, KeyCode.A, KeyCode.D);
            applyKeys(race.getPlayer(1), KeyCode.UP, KeyCode.DOWN, KeyCode.LEFT, KeyCode.RIGHT);
            // physics steps
            for (double left = dt; left > 0; left -= MAX_PHYSICS_STEP) {
                race.update(Math.min(left, MAX_PHYSICS_STEP));
            }
            // hud, sound, tire marks
            hud.update(dt);
            audio.update(race, dt);
            for (Player player : race.getPlayers()) {
                trackRenderer.addTireMarks(player.getIndex(), player.getVehicle());
            }
        }
        render();
        // winner popup timer
        if (race.getState() == RaceState.FINISHED && !winnerShown) {
            if (finishedSince < 0) finishedSince = screenTime;
            if (screenTime - finishedSince >= WINNER_POPUP_DELAY) showWinner();
        }
    }

    // draw everything
    private void render() {
        trackRenderer.update(screenTime);
        for (int i = 0; i < sprites.size(); i++) {
            sprites.get(i).update(race.getPlayer(i).getVehicle(), screenTime);
        }
        hud.render();
    }

    // fit world to window
    private void fitWorld(StackPane area) {
        double scale = Math.min(area.getWidth() / Track.WIDTH, area.getHeight() / Track.HEIGHT);
        if (scale > 0) {
            world.setScaleX(scale);
            world.setScaleY(scale);
        }
    }

    // apply player keys
    private void applyKeys(Player player, KeyCode gas, KeyCode brake, KeyCode left, KeyCode right) {
        player.setControls(heldKeys.contains(gas), heldKeys.contains(brake),
                heldKeys.contains(left), heldKeys.contains(right));
    }

    // key pressed
    private void onKeyPressed(KeyEvent event) {
        KeyCode key = event.getCode();
        switch (key) {
            case ESCAPE -> togglePause();
            case F3 -> trackRenderer.setDebugVisible(!trackRenderer.isDebugVisible());
            case W, S, A, D, UP, DOWN, LEFT, RIGHT -> heldKeys.add(key);
            default -> { return; }
        }
        event.consume();
    }

    // pause menu
    private void togglePause() {
        if (race.getState() == RaceState.FINISHED) return;
        paused = !paused;
        if (paused) audio.pause();
        else Sound.RESUME.play();
        pauseOverlay.setVisible(paused);
        heldKeys.clear();
    }

    // winner popup
    private void showWinner() {
        winnerShown = true;
        Sound.VICTORY.play();
        Player winner = race.getWinner();

        // winner name
        Label name = label("winner-name", winner.getDisplayName());
        name.getStyleClass().add("p" + winner.getNumber() + "-text");
        // result lines
        VBox results = new VBox(4);
        results.setAlignment(Pos.CENTER);
        for (Player player : race.getPlayers()) {
            results.getChildren().add(label("result-line", "P" + player.getNumber() + " " + player.getName()
                    + "   laps " + player.getLapsCompleted() + "/" + race.getTotalLaps()
                    + "   best lap " + GameUtils.formatTime(player.getBestLapTime())
                    + "   respawns " + player.getRespawnCount()));
        }
        // popup buttons
        Button restart = button("Restart", this::restartRace);
        HBox buttons = new HBox(14, restart, button("Back to Menu", this::backToMenu));
        buttons.setAlignment(Pos.CENTER);

        // show popup
        Label title = label("overlay-title", "WINNER!");
        title.getStyleClass().add("winner-title");
        winnerOverlay.getChildren().setAll(overlay(460, title, name,
                label("winner-time", "Total race time: " + GameUtils.formatTime(winner.getFinishTime())),
                results, buttons));
        winnerOverlay.setVisible(true);
        restart.requestFocus();
    }

    // label helper
    private static Label label(String styleClass, String text) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        return label;
    }

    // button helper
    private static Button button(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("overlay-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(event -> {
            action.run();
            Sound.CLICK.play();
        });
        return button;
    }

    // popup layer helper
    private static StackPane overlay(double minWidth, Node... content) {
        VBox panel = new VBox(12, content);
        panel.getStyleClass().add("overlay-panel");
        panel.setAlignment(Pos.CENTER);
        panel.setMinWidth(minWidth);
        panel.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane layer = new StackPane(panel);
        layer.getStyleClass().add("dimmer");
        return layer;
    }

    // stop screen
    private void stop() {
        if (gameLoop != null) gameLoop.stop();
        heldKeys.clear();
        if (window != null) window.focusedProperty().removeListener(focusListener);
        scene.removeEventFilter(KeyEvent.KEY_PRESSED, keyPressed);
        scene.removeEventFilter(KeyEvent.KEY_RELEASED, keyReleased);
        audio.close();
    }

    // restart race
    private void restartRace() {
        stop();
        app.startRace();
    }

    // back to menu
    private void backToMenu() {
        stop();
        app.showMenu();
    }
}
