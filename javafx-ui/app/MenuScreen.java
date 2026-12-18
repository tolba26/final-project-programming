package com.racing;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

// MenuScreen: vehicle selection menu before the race
public class MenuScreen {

    // stat bar limits
    private static final double BAR_MAX_SPEED = 360;
    private static final double BAR_MAX_ACCELERATION = 270;
    // texts
    private static final String[] STAT_NAMES = {"Top speed", "Acceleration", "Handling"};
    private static final String[] KEYS_TEXT = {
            "Keys:  W = gas   S = brake / reverse   A / D = steer",
            "Keys:  UP = gas   DOWN = brake / reverse   LEFT / RIGHT = steer"};
    // rules text
    private static final String RULES = "HOW TO WIN\n"
            + "- Follow the arrows. Cross 5 checkpoints in order, then the finish line = 1 lap.\n"
            + "- Hold S / DOWN to brake, then reverse.\n"
            + "- A wrong-way U-turn resets you after 0.5 seconds.\n"
            + "- Cones, barrels and rocks slow you down.\n"
            + "- Blue pads give a 2-second BOOST.\n"
            + "- Oil makes you slide without steering.\n"
            + "- Stay on the grass for " + Race.OFF_ROAD_RESPAWN_TIME + " seconds"
            + " and you respawn at your last checkpoint.\n"
            + "- Bump your rival: heavy vehicles push harder!\n\n"
            + "- Stuck at an obstacle for 1 second? Back to your checkpoint.\n\n"
            + "ESC = pause     F3 = show checkpoints     M = sound";

    // fields
    private final BorderPane root = new BorderPane();
    private final ToggleGroup lapsGroup = new ToggleGroup();

    // per player controls
    private final TextField[] nameFields = new TextField[2];
    private final List<ComboBox<VehicleType>> vehicleBoxes = new ArrayList<>();
    private final StackPane[] previews = new StackPane[2];
    private final Theme.Bar[][] statBars = new Theme.Bar[2][3];
    private final Label[][] statValues = new Label[2][3];
    private final Label[] specialLabels = new Label[2];

    // build menu layout
    public MenuScreen(Main app) {
        // title
        VBox titleBox = new VBox(6, label(Theme::menuTitle, "TOP-DOWN RACING"),
                Images.view("flag", 324, 18),
                label(Theme::menuSubtitle, "Choose your vehicles, pick the laps, and race!"));
        titleBox.setAlignment(Pos.CENTER);

        // cards row
        HBox cards = new HBox(24, createPlayerCard(0, VehicleType.SPORTS_CAR),
                createCenterColumn(app), createPlayerCard(1, VehicleType.BIKE));
        cards.setAlignment(Pos.CENTER);

        VBox content = new VBox(22, titleBox, cards);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(24));

        // scroll wrapper
        ScrollPane scroll = new ScrollPane(content);
        Theme.menuScroll(scroll);
        Theme.menuBackground(content);
        root.setCenter(scroll);
        Theme.menuBackground(root);
    }

    // getter
    public BorderPane getRoot() { return root; }

    // create race
    public Race createRace() {
        int laps = (Integer) lapsGroup.getSelectedToggle().getUserData();
        return new Race(playerName(0), vehicleBoxes.get(0).getValue(), playerName(1), vehicleBoxes.get(1).getValue(), laps);
    }

    // player name
    private String playerName(int i) {
        String text = nameFields[i].getText().trim();
        if (text.isEmpty()) return "Player " + (i + 1);
        return text.length() > 14 ? text.substring(0, 14) : text;
    }

    // label helper
    private static Label label(Consumer<Label> style, String text) {
        Label label = Theme.label(text);
        style.accept(label);
        label.setWrapText(true);
        return label;
    }

    // player card
    private VBox createPlayerCard(int i, VehicleType startVehicle) {
        int number = i + 1;

        // name field
        nameFields[i] = new TextField("Player " + (i + 1));
        nameFields[i].setPromptText("Your name");
        Theme.field(nameFields[i]);

        // vehicle dropdown
        ComboBox<VehicleType> vehicleBox = new ComboBox<>();
        vehicleBoxes.add(vehicleBox);
        vehicleBox.getItems().addAll(VehicleType.values());
        Theme.combo(vehicleBox);
        vehicleBox.setMaxWidth(Double.MAX_VALUE);
        vehicleBox.setValue(startVehicle);
        vehicleBox.setOnAction(event -> {
            showVehicle(i);
            Sound.SELECT.play();
        });

        // preview box
        previews[i] = new StackPane();
        Theme.preview(previews[i]);
        previews[i].setPrefHeight(120);

        // stat bars
        GridPane stats = new GridPane();
        stats.setHgap(8);
        stats.setVgap(6);
        for (int row = 0; row < 3; row++) {
            statBars[i][row] = Theme.createBar(140, 14, Theme.barFill(number));
            statValues[i][row] = Theme.label("");
            statValues[i][row].setMinWidth(80);
            Label statName = Theme.label(STAT_NAMES[row]);
            statName.setMinWidth(90);
            stats.addRow(row, statName, statBars[i][row], statValues[i][row]);
        }

        // special effect text
        specialLabels[i] = label(Theme::specialText, "");
        specialLabels[i].setMinHeight(40);

        // assemble card
        Label title = label(Theme::cardTitle, "PLAYER " + number);
        Theme.playerText(title, number);
        VBox card = new VBox(10, title, Theme.label("Name"), nameFields[i],
                Theme.label("Vehicle"), vehicleBox, previews[i], stats, specialLabels[i],
                label(Theme::keysText, KEYS_TEXT[i]));
        Theme.playerCard(card, number);
        showVehicle(i);
        return card;
    }

    // refresh vehicle preview
    private void showVehicle(int i) {
        VehicleType type = vehicleBoxes.get(i).getValue();
        if (type == null) return;
        Vehicle sample = type.createVehicle();

        // stat values
        Theme.setBar(statBars[i][0], sample.getMaxSpeed() / BAR_MAX_SPEED);
        Theme.setBar(statBars[i][1], sample.getAcceleration() / BAR_MAX_ACCELERATION);
        Theme.setBar(statBars[i][2], sample.getHandling());
        statValues[i][0].setText(Math.round(sample.getMaxSpeed() * GameUtils.PIXELS_TO_KMH) + " km/h");
        statValues[i][1].setText(String.valueOf(Math.round(sample.getAcceleration())));
        statValues[i][2].setText(Math.round(sample.getHandling() * 100) + " %");
        specialLabels[i].setText(sample.getSpecialEffect());

        // preview picture
        ImageView picture = VehicleSprite.createBody(type, i);
        picture.setScaleX(2.4);
        picture.setScaleY(2.4);
        picture.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.rgb(0, 0, 0, 0.55), 7, 0.15, 2, 3));
        previews[i].getChildren().setAll(new Group(picture));
    }

    // center column
    private VBox createCenterColumn(Main app) {
        // lap buttons
        HBox lapButtons = new HBox(8);
        lapButtons.setAlignment(Pos.CENTER);
        for (int laps : new int[]{1, 3, 5}) {
            ToggleButton button = new ToggleButton(String.valueOf(laps));
            button.setUserData(laps);
            button.setToggleGroup(lapsGroup);
            Theme.lapButton(button);
            button.setSelected(laps == 3);
            button.setOnAction(event -> Sound.CLICK.play());
            lapButtons.getChildren().add(button);
        }
        // keep one lap choice selected
        lapsGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null && oldToggle != null) lapsGroup.selectToggle(oldToggle);
        });

        // start button
        Button startButton = new Button("START RACE");
        Theme.startButton(startButton);
        startButton.setDefaultButton(true);
        startButton.setOnAction(event -> {
            app.startRace();
            Sound.CLICK.play();
        });

        // assemble column
        VBox center = new VBox(18, label(Theme::cardTitle, "NUMBER OF LAPS"), lapButtons, startButton,
                Sound.createButton(), label(Theme::rulesText, RULES));
        center.setAlignment(Pos.TOP_CENTER);
        Theme.centerCard(center);
        return center;
    }
}
