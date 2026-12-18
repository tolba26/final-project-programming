package com.racing;

import static com.racing.Theme.*;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.Stop;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

// RaceTheme: colors, fonts and shapes of the race screen and HUD
public final class RaceTheme {

    // race-only fonts and colors
    private static final String MONO_FONT = "Consolas";
    private static final Color AMBER = Color.web("#ffca28");
    private static final Color NIGHT = Color.web("#0b0f17");

    // no instances
    private RaceTheme() { }

    // dark race background
    public static void raceBackground(Region region) {
        region.setBackground(new Background(new BackgroundFill(NIGHT, CornerRadii.EMPTY, Insets.EMPTY)));
    }

    // top bar
    public static void hud(HBox box) {
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(6, 14, 6, 14));
        box.setBackground(new Background(new BackgroundFill(
                vertical(Color.web("#263042"), Color.web("#151b27")), CornerRadii.EMPTY, Insets.EMPTY)));
        box.setBorder(edges(Color.TRANSPARENT, Color.TRANSPARENT, GOLD, Color.TRANSPARENT, 0, 0, 0, 2, 0));
        box.setEffect(shadow(rgba(0, 0, 0, 0.6), 12, 0.2, 0, 3));
    }

    // player box in the top bar
    public static void hudPlayer(Region box, int playerNumber) {
        Color edge = edgeColor(playerNumber);
        box.setPrefWidth(320);
        box.setMinWidth(260);
        box.setPadding(new Insets(6, 12, 6, 12));
        box.setBackground(fill(horizontal(rgba(255, 255, 255, 0.07), rgba(255, 255, 255, 0.02)), 12));
        box.setBorder(edges(Color.TRANSPARENT, Color.TRANSPARENT, Color.TRANSPARENT, edge, 12, 0, 0, 0, 5));
    }

    // player name in the top bar
    public static void hudName(Label label, int playerNumber) {
        text(label, UI_FONT, FontWeight.BOLD, FontPosture.REGULAR, 16, playerNumber == 1 ? P1_TEXT : P2_TEXT);
    }

    // small gray text
    public static void hudSmall(Label label) {
        text(label, UI_FONT, FontWeight.NORMAL, FontPosture.REGULAR, 11, MUTED_TEXT);
    }

    // lap text
    public static void hudLap(Label label) {
        text(label, UI_FONT, FontWeight.BOLD, FontPosture.REGULAR, 15, Color.WHITE);
    }

    // speed text
    public static void hudSpeed(Label label) {
        text(label, UI_FONT, FontWeight.BOLD, FontPosture.REGULAR, 13, TEXT);
        label.setMinWidth(70);
    }

    // status text
    public static void hudStatus(Label label) {
        text(label, UI_FONT, FontWeight.BOLD, FontPosture.REGULAR, 12, AMBER);
        label.setEffect(shadow(rgba(255, 160, 0, 0.6), 6, 0.2, 0, 0));
    }

    // timer text
    public static void hudTimer(Label label) {
        text(label, MONO_FONT, FontWeight.BOLD, FontPosture.REGULAR, 18, AMBER);
        label.setEffect(shadow(rgba(255, 160, 0, 0.45), 10, 0.2, 0, 0));
    }

    // traffic light housing
    public static void trafficLight(HBox box) {
        box.setAlignment(Pos.CENTER);
        box.setSpacing(10);
        box.setPadding(new Insets(8, 14, 8, 14));
        box.setBackground(fill(vertical(Color.web("#37474f"), Color.web("#1c262b")), 14));
        box.setBorder(outline(Color.web("#0d1215"), 14, 2));
        box.setEffect(shadow(rgba(0, 0, 0, 0.8), 14, 0.3, 0, 4));
    }

    // big countdown number (go = green)
    public static void countdown(Label label, boolean go) {
        if (go) {
            text(label, UI_FONT, FontWeight.BLACK, FontPosture.ITALIC, 120,
                    vertical(Color.web("#b9f6ca"), Color.web("#00e676")));
            label.setEffect(shadow(rgba(0, 230, 118, 0.8), 28, 0.35, 0, 0));
        } else {
            text(label, UI_FONT, FontWeight.BLACK, FontPosture.ITALIC, 120,
                    vertical(Color.WHITE, Color.web("#ffe082")));
            label.setEffect(shadow(rgba(0, 0, 0, 0.85), 22, 0.4, 0, 4));
        }
    }

    // lap message banner
    public static void raceMessage(Label label) {
        text(label, UI_FONT, FontWeight.BOLD, FontPosture.ITALIC, 26, Color.WHITE);
        label.setBackground(new Background(new BackgroundFill(
                horizontal(new Stop(0, rgba(0, 0, 0, 0)), new Stop(0.15, rgba(0, 0, 0, 0.75)),
                        new Stop(0.85, rgba(0, 0, 0, 0.75)), new Stop(1, rgba(0, 0, 0, 0))),
                CornerRadii.EMPTY, Insets.EMPTY)));
        label.setPadding(new Insets(8, 48, 8, 48));
        label.setTranslateY(18);
    }

    // dark layer behind popups
    public static void dimmer(Region region) {
        region.setBackground(new Background(new BackgroundFill(
                radial(0.5, 0.5, 0.8, new Stop(0, rgba(0, 0, 0, 0.35)), new Stop(1, rgba(0, 0, 0, 0.8))),
                CornerRadii.EMPTY, Insets.EMPTY)));
    }

    // popup panel
    public static void overlayPanel(Region panel) {
        panel.setPadding(new Insets(26, 34, 26, 34));
        panel.setBackground(fill(vertical(Color.web("#2a3448"), Color.web("#171d2a")), 18));
        panel.setBorder(outline(GOLD, 18, 2));
        panel.setEffect(shadow(rgba(255, 193, 7, 0.3), 36, 0.15, 0, 0));
    }

    // popup title
    public static void overlayTitle(Label label) {
        text(label, UI_FONT, FontWeight.BLACK, FontPosture.REGULAR, 34, Color.WHITE);
    }

    // winner title
    public static void winnerTitle(Label label) {
        text(label, UI_FONT, FontWeight.BLACK, FontPosture.ITALIC, 48,
                vertical(new Stop(0, Color.web("#fff8e1")), new Stop(0.5, Color.web("#ffca28")),
                        new Stop(1, Color.web("#ff8f00"))));
        label.setEffect(shadow(rgba(255, 140, 0, 0.7), 20, 0.25, 0, 2));
    }

    // winner name
    public static void winnerName(Label label, int playerNumber) {
        text(label, UI_FONT, FontWeight.BOLD, FontPosture.REGULAR, 26, playerNumber == 1 ? P1_TEXT : P2_TEXT);
    }

    // winner time
    public static void winnerTime(Label label) {
        text(label, UI_FONT, FontWeight.NORMAL, FontPosture.REGULAR, 17, TEXT);
    }

    // result line
    public static void resultLine(Label label) {
        text(label, MONO_FONT, FontWeight.NORMAL, FontPosture.REGULAR, 12, SOFT_TEXT);
    }

    // popup button
    public static void overlayButton(Button button) {
        button.setFont(font(UI_FONT, FontWeight.BOLD, FontPosture.REGULAR, 16));
        button.setPadding(new Insets(10, 22, 10, 22));
        button.setCursor(Cursor.HAND);
        overlayLook(button);
        // hover gold
        button.hoverProperty().addListener((obs, before, now) -> overlayLook(button));
        button.pressedProperty().addListener((obs, before, now) -> overlayLook(button));
    }

    // popup button colors
    private static void overlayLook(Button button) {
        buttonLook(button, button.isHover(), button.isHover(), button.isPressed(), 10);
    }
}
