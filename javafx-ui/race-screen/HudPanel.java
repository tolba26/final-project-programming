package com.racing;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import java.util.function.Consumer;

// HudPanel: lap, speed and timer of each player on screen
public class HudPanel {

    // message time
    private static final double MESSAGE_TIME = 2.0;

    // fields
    private final Race race;
    private final HBox root = new HBox();

    // per player labels
    private final Label[] timerLabels = new Label[2];
    private final Label[] lapLabels = new Label[2], checkpointLabels = new Label[2];
    private final Label[] speedLabels = new Label[2], statusLabels = new Label[2];
    private final Theme.Bar[] speedBars = new Theme.Bar[2];
    private final boolean[] boostShown = new boolean[2];
    private final int[] lastKnownLaps = new int[2];

    // countdown and lap message
    private final Label countdownLabel = Theme.label("");
    private final Circle[] lights = new Circle[3];
    private final VBox countdownBox = new VBox(6);
    private final Label messageLabel = label(RaceTheme::raceMessage, "");
    private boolean goShown;
    private double messageTimer;

    // build hud
    public HudPanel(Race race) {
        this.race = race;

        // top bar
        VBox center = new VBox(2, label(RaceTheme::hudSmall, "ESC pause  |  F3 gates"), Sound.createButton());
        center.setAlignment(Pos.CENTER);
        RaceTheme.hud(root);
        root.getChildren().addAll(createPlayerBox(race.getPlayer(0)), spacer(), center,
                spacer(), createPlayerBox(race.getPlayer(1)));

        // countdown lights
        RaceTheme.countdown(countdownLabel, false);
        HBox lightRow = new HBox();
        RaceTheme.trafficLight(lightRow);
        lightRow.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        for (int i = 0; i < lights.length; i++) {
            lights[i] = new Circle(13);
            lights[i].setStroke(Color.rgb(0, 0, 0, 0.6));
            lightRow.getChildren().add(lights[i]);
        }
        countdownBox.getChildren().addAll(lightRow, countdownLabel);
        countdownBox.setAlignment(Pos.CENTER);
        countdownBox.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        countdownBox.setMouseTransparent(true);

        // lap message
        messageLabel.setMouseTransparent(true);
        messageLabel.setVisible(false);
        StackPane.setAlignment(messageLabel, Pos.TOP_CENTER);
    }

    // getters
    public HBox getNode() { return root; }
    public Node getCountdownNode() { return countdownBox; }
    public Label getMessageLabel() { return messageLabel; }

    // label helper
    private static Label label(Consumer<Label> style, String text) {
        Label label = Theme.label(text);
        style.accept(label);
        return label;
    }

    // spacer helper
    private static Region spacer() {
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        return space;
    }

    // player box
    private VBox createPlayerBox(Player player) {
        int i = player.getIndex();
        int number = player.getNumber();

        // name and timer row
        Label name = label(l -> RaceTheme.hudName(l, number), "P" + number + "  " + player.getName());
        timerLabels[i] = label(RaceTheme::hudTimer, "00:00.00");
        HBox titleRow = new HBox(10, name, label(RaceTheme::hudSmall, player.getVehicle().getName()),
                label(RaceTheme::hudSmall, "TIME"), timerLabels[i]);

        // lap and status row
        lapLabels[i] = label(RaceTheme::hudLap, "");
        checkpointLabels[i] = label(RaceTheme::hudSmall, "");
        statusLabels[i] = label(RaceTheme::hudStatus, "");
        statusLabels[i].setMinWidth(Region.USE_PREF_SIZE);
        HBox lapRow = new HBox(12, lapLabels[i], checkpointLabels[i], statusLabels[i]);

        // speed row
        speedBars[i] = Theme.createBar(190, 14, Theme.barFill(number));
        speedLabels[i] = label(RaceTheme::hudSpeed, "");
        HBox speedRow = new HBox(8, speedBars[i], speedLabels[i]);
        speedRow.setAlignment(Pos.CENTER_LEFT);

        // assemble box
        titleRow.setAlignment(Pos.BASELINE_LEFT);
        lapRow.setAlignment(Pos.BASELINE_LEFT);
        VBox box = new VBox(3, titleRow, lapRow, speedRow);
        RaceTheme.hudPlayer(box, number);
        return box;
    }

    // lap messages update
    public void update(double dt) {
        for (Player player : race.getPlayers()) {
            int laps = player.getLapsCompleted();
            if (laps == lastKnownLaps[player.getIndex()]) continue;
            lastKnownLaps[player.getIndex()] = laps;
            if (!player.isFinished()) {
                String lap = laps == race.getTotalLaps() - 1 ? "FINAL LAP!" : "Lap " + (laps + 1) + "/" + race.getTotalLaps();
                messageLabel.setText(player.getName() + ": " + lap);
                messageLabel.setVisible(true);
                messageTimer = MESSAGE_TIME;
            }
        }
        // hide message
        if (messageTimer > 0) {
            messageTimer -= dt;
            if (messageTimer <= 0) messageLabel.setVisible(false);
        }
    }

    // render every frame
    public void render() {
        for (Player player : race.getPlayers()) renderPlayer(player);
        renderCountdown();
    }

    // render one player
    private void renderPlayer(Player player) {
        int i = player.getIndex();
        Vehicle vehicle = player.getVehicle();
        int totalLaps = race.getTotalLaps();
        timerLabels[i].setText(GameUtils.formatTime(player.getRaceTime()));

        // lap and checkpoints
        int currentLap = Math.min(player.getLapsCompleted() + 1, totalLaps);
        lapLabels[i].setText(player.isFinished() ? "FINISHED" : "Lap " + currentLap + "/" + totalLaps);
        checkpointLabels[i].setText("Checkpoints " + player.getNextCheckpointIndex()
                + "/" + race.getTrack().getCheckpoints().size());

        // speed bar
        double speed = Math.abs(vehicle.getSpeed());
        Theme.setBar(speedBars[i], Math.min(1.0, speed / vehicle.getMaxSpeed()));
        speedLabels[i].setText(Math.round(speed * GameUtils.PIXELS_TO_KMH) + " km/h");

        // status and boost style
        statusLabels[i].setText(statusText(player));
        if (vehicle.isBoosting() != boostShown[i]) {
            boostShown[i] = vehicle.isBoosting();
            Theme.boostBar(speedBars[i], boostShown[i]);
        }
    }

    // status text
    private String statusText(Player player) {
        Vehicle vehicle = player.getVehicle();
        if (vehicle.isRespawning()) {
            return player.wasRespawnedForWrongWay() ? "WRONG WAY!" : "RESPAWN...";
        }
        if (player.getWrongWayTime() > 0) {
            return String.format("WRONG WAY! %.1f", Math.max(0, Race.WRONG_WAY_RESPAWN_TIME - player.getWrongWayTime()));
        }
        if (!vehicle.isOnRoad()) {
            return String.format("OFF ROAD! %.1f", Math.max(0, Race.OFF_ROAD_RESPAWN_TIME - player.getOffRoadTime()));
        }
        if (vehicle.isSliding()) return "OIL SLICK!";
        if (vehicle.isSpinning()) return "SPIN OUT!";
        if (vehicle.isBoosting()) return "BOOST!";
        if (vehicle.getSpeed() < -1) return "REVERSE";
        return "";
    }

    // countdown lights
    private void renderCountdown() {
        String text = race.getCountdownText();
        countdownLabel.setText(text);
        countdownBox.setVisible(!text.isEmpty());

        // numbers and red lights
        if (race.getState() == RaceState.COUNTDOWN) {
            double timer = race.getCountdownTimer();
            double scale = 0.8 + 0.9 * (timer - Math.floor(timer));
            countdownLabel.setScaleX(scale);
            countdownLabel.setScaleY(scale);
            countdownBox.setOpacity(1);
            if (goShown) {
                goShown = false;
                RaceTheme.countdown(countdownLabel, false);
            }
            int redLights = 4 - (int) Math.ceil(timer);
            for (int i = 0; i < lights.length; i++) {
                lights[i].setFill(i < redLights ? Color.web("#ff1744") : Color.web("#3a0d0d"));
            }
        } else if (!text.isEmpty()) {
            // go text and green lights
            countdownLabel.setScaleX(1.5);
            countdownLabel.setScaleY(1.5);
            countdownBox.setOpacity(Math.max(0, 1 - race.getRaceTime() / 0.8));
            if (!goShown) {
                goShown = true;
                RaceTheme.countdown(countdownLabel, true);
            }
            for (Circle light : lights) light.setFill(Color.web("#00e676"));
        }
    }
}
