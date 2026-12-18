package com.racing;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ListCell;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

// Theme: shared colors, fonts and the menu look (no CSS)
public final class Theme {

    // font families
    static final String UI_FONT = "Segoe UI";

    // main colors
    static final Color TEXT = Color.web("#eceff1");
    static final Color GOLD = Color.web("#ffc107");
    private static final Color DARK_TEXT = Color.web("#1b1f27");
    static final Color SOFT_TEXT = Color.web("#b0bec5");
    static final Color MUTED_TEXT = Color.web("#90a4ae");

    // player colors
    private static final Color P1_EDGE = Color.web("#e53935");
    private static final Color P2_EDGE = Color.web("#1e88e5");
    static final Color P1_TEXT = Color.web("#ff6b66");
    static final Color P2_TEXT = Color.web("#5cb3ff");

    // no instances
    private Theme() { }

    // ---------- helpers ----------

    // font shortcut
    static Font font(String family, FontWeight weight, FontPosture posture, double size) {
        return Font.font(family, weight, posture, size);
    }

    // rgba color
    static Color rgba(int red, int green, int blue, double alpha) {
        return Color.rgb(red, green, blue, alpha);
    }

    // top to bottom gradient
    static LinearGradient vertical(Stop... stops) {
        return new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE, stops);
    }

    // two color vertical gradient
    static LinearGradient vertical(Color top, Color bottom) {
        return vertical(new Stop(0, top), new Stop(1, bottom));
    }

    // left to right gradient
    static LinearGradient horizontal(Stop... stops) {
        return new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE, stops);
    }

    // two color horizontal gradient
    static LinearGradient horizontal(Color left, Color right) {
        return horizontal(new Stop(0, left), new Stop(1, right));
    }

    // radial gradient from a center point
    static RadialGradient radial(double centerX, double centerY, double radius, Stop... stops) {
        return new RadialGradient(0, 0, centerX, centerY, radius, true, CycleMethod.NO_CYCLE, stops);
    }

    // one rounded fill
    static Background fill(Paint paint, double radius) {
        return new Background(new BackgroundFill(paint, new CornerRadii(radius), Insets.EMPTY));
    }

    // one rounded line around a node
    static Border outline(Paint paint, double radius, double width) {
        return new Border(new BorderStroke(paint, BorderStrokeStyle.SOLID,
                new CornerRadii(radius), new BorderWidths(width)));
    }

    // different color and width per side
    static Border edges(Paint top, Paint right, Paint bottom, Paint left,
                                double radius, double topWidth, double rightWidth,
                                double bottomWidth, double leftWidth) {
        return new Border(new BorderStroke(top, right, bottom, left,
                BorderStrokeStyle.SOLID, BorderStrokeStyle.SOLID,
                BorderStrokeStyle.SOLID, BorderStrokeStyle.SOLID,
                new CornerRadii(radius), new BorderWidths(topWidth, rightWidth, bottomWidth, leftWidth),
                Insets.EMPTY));
    }

    // same color with another opacity
    private static Color faded(Color color, double alpha) {
        return Color.color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    // drop shadow shortcut
    static DropShadow shadow(Color color, double radius, double spread, double offsetX, double offsetY) {
        return new DropShadow(BlurType.GAUSSIAN, color, radius, spread, offsetX, offsetY);
    }

    // font and color of a label
    static void text(Labeled node, String family, FontWeight weight, FontPosture posture,
                             double size, Paint color) {
        node.setFont(font(family, weight, posture, size));
        node.setTextFill(color);
    }

    // player edge color
    static Color edgeColor(int playerNumber) {
        return playerNumber == 1 ? P1_EDGE : P2_EDGE;
    }

    // ---------- labels ----------

    // default label
    public static Label label(String text) {
        Label label = new Label(text);
        text(label, UI_FONT, FontWeight.NORMAL, FontPosture.REGULAR, 13, TEXT);
        return label;
    }

    // player name color
    public static void playerText(Label label, int playerNumber) {
        label.setTextFill(playerNumber == 1 ? P1_TEXT : P2_TEXT);
    }

    // ---------- progress bars ----------

    // our own bar: track and fill
    public static class Bar extends StackPane {
        private final Region fill = new Region();
        private final Paint normalFill;
        private final double fillWidth;
        private final double fillHeight;

        // build track and fill
        private Bar(double width, double height, Paint normalFill) {
            this.normalFill = normalFill;
            this.fillWidth = width - 2;
            this.fillHeight = height - 2;
            setMinSize(width, height);
            setPrefSize(width, height);
            setMaxSize(width, height);
            setAlignment(Pos.CENTER_LEFT);
            setPadding(new Insets(1));
            setBackground(fill(vertical(Color.web("#11161f"), Color.web("#2a3344")), 7));
            fill.setMinHeight(fillHeight);
            fill.setPrefHeight(fillHeight);
            fill.setMaxHeight(fillHeight);
            fill.setBackground(fill(normalFill, 7));
            getChildren().add(fill);
        }
    }

    // bar color of a player
    public static LinearGradient barFill(int playerNumber) {
        if (playerNumber == 1) {
            return vertical(new Stop(0, Color.web("#ff8a80")), new Stop(0.55, Color.web("#e53935")),
                    new Stop(1, Color.web("#b71c1c")));
        }
        return vertical(new Stop(0, Color.web("#82b1ff")), new Stop(0.55, Color.web("#1e88e5")),
                new Stop(1, Color.web("#0d47a1")));
    }

    // create bar
    public static Bar createBar(double width, double height, Paint fill) {
        Bar bar = new Bar(width, height, fill);
        setBar(bar, 0);
        return bar;
    }

    // bar fraction 0 to 1
    public static void setBar(Bar bar, double fraction) {
        double width = bar.fillWidth * Math.max(0, Math.min(1, fraction));
        bar.fill.setMinWidth(width);
        bar.fill.setPrefWidth(width);
        bar.fill.setMaxWidth(width);
    }

    // boost glow on the bar
    public static void boostBar(Bar bar, boolean boosting) {
        if (boosting) {
            bar.fill.setBackground(fill(horizontal(new Stop(0, Color.web("#ffe082")),
                    new Stop(0.5, Color.web("#ffab00")), new Stop(1, Color.web("#ff3d00"))), 7));
            bar.fill.setEffect(shadow(rgba(255, 145, 0, 0.9), 10, 0.3, 0, 0));
        } else {
            bar.fill.setBackground(fill(bar.normalFill, 7));
            bar.fill.setEffect(null);
        }
    }

    // ---------- sound button ----------

    // sound button
    public static void soundButton(Button button) {
        button.setFont(font(UI_FONT, FontWeight.BOLD, FontPosture.REGULAR, 11));
        button.setPadding(new Insets(3, 12, 3, 12));
        button.setCursor(Cursor.HAND);
        soundLook(button, false);
        // hover glow
        button.hoverProperty().addListener((obs, before, hovered) -> soundLook(button, hovered));
    }

    // sound button colors
    private static void soundLook(Button button, boolean hovered) {
        button.setTextFill(hovered ? Color.web("#ffe082") : Color.web("#cfd8dc"));
        button.setBackground(fill(hovered ? rgba(255, 193, 7, 0.18) : rgba(255, 255, 255, 0.07), 20));
        button.setBorder(outline(rgba(255, 255, 255, 0.18), 20, 1));
    }

    // ---------- menu ----------

    // night blue background
    public static void menuBackground(Region region) {
        region.setBackground(new Background(
                new BackgroundFill(vertical(Color.web("#182233"), Color.web("#0b0f17")),
                        CornerRadii.EMPTY, Insets.EMPTY)));
    }

    // scroll area without borders
    public static void menuScroll(ScrollPane scroll) {
        menuBackground(scroll);
        scroll.setPadding(Insets.EMPTY);
        scroll.setBorder(null);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
    }

    // menu title
    public static void menuTitle(Label label) {
        text(label, UI_FONT, FontWeight.BLACK, FontPosture.ITALIC, 52,
                vertical(new Stop(0, Color.web("#fff8e1")), new Stop(0.45, Color.web("#ffca28")),
                        new Stop(1, Color.web("#ff8f00"))));
        label.setEffect(shadow(rgba(255, 140, 0, 0.65), 22, 0.25, 0, 3));
    }

    // menu subtitle
    public static void menuSubtitle(Label label) {
        text(label, UI_FONT, FontWeight.NORMAL, FontPosture.REGULAR, 15, SOFT_TEXT);
    }

    // player card
    public static void playerCard(VBox card, int playerNumber) {
        card(card, edgeColor(playerNumber), 0.35, 340);
    }

    // center card
    public static void centerCard(VBox card) {
        card(card, GOLD, 0.25, 300);
    }

    // glassy card with colored top edge
    private static void card(VBox card, Color edge, double sideAlpha, double width) {
        Color side = faded(edge, sideAlpha);
        card.setPrefWidth(width);
        card.setPadding(new Insets(18));
        card.setBackground(fill(vertical(Color.web("#2a3448"), Color.web("#1b2232")), 16));
        card.setBorder(edges(edge, side, side, side, 16, 4, 1, 1, 1));
        card.setEffect(shadow(rgba(0, 0, 0, 0.6), 24, 0.15, 0, 6));
    }

    // card title
    public static void cardTitle(Label label) {
        text(label, UI_FONT, FontWeight.BOLD, FontPosture.REGULAR, 18, TEXT);
    }

    // vehicle preview: asphalt
    public static void preview(Region region) {
        region.setBackground(new Background(
                new BackgroundFill(radial(0.5, 0.5, 0.7, new Stop(0, Color.web("#4a5260")),
                        new Stop(1, Color.web("#2a2f38"))), new CornerRadii(12), Insets.EMPTY)));
        region.setBorder(outline(rgba(255, 255, 255, 0.12), 12, 1));
    }

    // special effect text
    public static void specialText(Label label) {
        text(label, UI_FONT, FontWeight.NORMAL, FontPosture.ITALIC, 13, Color.web("#ffe082"));
    }

    // keys text
    public static void keysText(Label label) {
        text(label, UI_FONT, FontWeight.NORMAL, FontPosture.REGULAR, 12, MUTED_TEXT);
    }

    // rules text
    public static void rulesText(Label label) {
        text(label, UI_FONT, FontWeight.NORMAL, FontPosture.REGULAR, 12, SOFT_TEXT);
        label.setLineSpacing(2);
    }

    // name field
    public static void field(TextField field) {
        field.setFont(font(UI_FONT, FontWeight.NORMAL, FontPosture.REGULAR, 14));
        field.setBackground(fill(Color.web("#8997ab"), 8));
        field.setBorder(outline(Color.web("#9aa5b5"), 8, 1));
    }

    // vehicle dropdown font
    public static <T> void combo(ComboBox<T> box) {
        box.setCellFactory(list -> comboCell());
        var selected = Theme.<T>comboCell();
        selected.setTextFill(TEXT);
        selected.setBackground(Background.EMPTY);
        box.setButtonCell(selected);
        box.setBackground(fill(Color.web("#344159"), 8));
        box.skinProperty().addListener((obs, oldSkin, skin) -> {
            if (box.lookup(".arrow") instanceof Region arrow) arrow.setBackground(fill(TEXT, 0));
        });
    }

    // dropdown cell
    private static <T> ListCell<T> comboCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
                setFont(font(UI_FONT, FontWeight.NORMAL, FontPosture.REGULAR, 14));
            }
        };
    }

    // lap button
    public static void lapButton(ToggleButton button) {
        button.setFont(font(UI_FONT, FontWeight.BOLD, FontPosture.REGULAR, 18));
        button.setMinSize(62, 44);
        button.setCursor(Cursor.HAND);
        lapLook(button);
        // selected, hover and pressed colors
        button.selectedProperty().addListener((obs, before, now) -> lapLook(button));
        button.hoverProperty().addListener((obs, before, now) -> lapLook(button));
        button.pressedProperty().addListener((obs, before, now) -> lapLook(button));
    }

    // lap button colors
    private static void lapLook(ToggleButton button) {
        buttonLook(button, button.isSelected(), button.isHover(), button.isPressed(), 10);
        button.setEffect(button.isSelected() ? shadow(rgba(255, 193, 7, 0.6), 12, 0.2, 0, 0) : null);
    }

    // start button
    public static void startButton(Button button) {
        text(button, UI_FONT, FontWeight.BLACK, FontPosture.REGULAR, 22, DARK_TEXT);
        button.setPadding(new Insets(14, 34, 14, 34));
        button.setCursor(Cursor.HAND);
        button.setEffect(shadow(rgba(255, 160, 0, 0.6), 20, 0.25, 0, 3));
        startLook(button);
        // hover and pressed
        button.hoverProperty().addListener((obs, before, now) -> startLook(button));
        button.pressedProperty().addListener((obs, before, now) -> startLook(button));
    }

    // start button colors
    private static void startLook(Button button) {
        LinearGradient normal = vertical(new Stop(0, Color.web("#fff176")), new Stop(0.5, Color.web("#ffc107")),
                new Stop(1, Color.web("#ff8f00")));
        LinearGradient lit = vertical(new Stop(0, Color.web("#fff9c4")), new Stop(0.5, Color.web("#ffd54f")),
                new Stop(1, Color.web("#ffa000")));
        button.setBackground(fill(button.isHover() ? lit : normal, 14));
        button.setTranslateY(button.isPressed() ? 2 : 0);
    }

    // shared button colors: dark or gold
    static void buttonLook(ButtonBase button, boolean gold, boolean hover, boolean pressed, double radius) {
        Paint body;
        if (gold) body = pressed ? vertical(Color.web("#ffc107"), Color.web("#ffa000"))
                : vertical(Color.web("#ffd54f"), Color.web("#ffc107"));
        else if (pressed) body = vertical(Color.web("#222b3d"), Color.web("#2d384f"));
        else if (hover) body = vertical(Color.web("#46557a"), Color.web("#34415c"));
        else body = vertical(Color.web("#3a4761"), Color.web("#283246"));
        // border layer first, body on top
        button.setBackground(new Background(
                new BackgroundFill(Color.web("#0b0f17"), new CornerRadii(radius), Insets.EMPTY),
                new BackgroundFill(body, new CornerRadii(radius - 1), new Insets(1))));
        button.setTextFill(gold ? DARK_TEXT : TEXT);
    }
}
