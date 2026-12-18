package com.racing;

import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;

// TrackRenderer: draws track, objects, tire marks and checkpoints
public class TrackRenderer {

    // object margins
    private static final double MARGIN = 16;
    private static final double OIL_MARGIN = 1.2;

    // fields
    private final Track track;
    private final Group root = new Group();
    private final Group checkpointLayer = new Group();
    private final GraphicsContext marks;
    private final List<TrackObject> objects = new ArrayList<>();
    private final List<ImageView> objectViews = new ArrayList<>();
    private final double[][] lastWheels = new double[2][];

    // build layers
    public TrackRenderer(Track track) {
        this.track = track;

        // background and tire marks
        Canvas markCanvas = new Canvas(Track.WIDTH, Track.HEIGHT);
        marks = markCanvas.getGraphicsContext2D();
        marks.setLineCap(StrokeLineCap.ROUND);
        root.getChildren().addAll(Images.view("track", Track.WIDTH, Track.HEIGHT), markCanvas);

        // track objects
        for (TrackObject object : track.getTrackObjects()) {
            ImageView view = createObjectView(object);
            view.setTranslateX(object.getX());
            view.setTranslateY(object.getY());
            objects.add(object);
            objectViews.add(view);
            root.getChildren().add(view);
        }
        createCheckpointLayer();
    }

    // getter
    public Group getNode() {
        return root;
    }

    // debug toggle
    public void setDebugVisible(boolean visible) { checkpointLayer.setVisible(visible); }
    public boolean isDebugVisible() { return checkpointLayer.isVisible(); }

    // object animations
    public void update(double time) {
        for (int i = 0; i < objects.size(); i++) {
            // pop when touched
            double scale = 1 + 0.35 * objects.get(i).getFlashAmount();
            objectViews.get(i).setScaleX(scale);
            objectViews.get(i).setScaleY(scale);
            // boost pad pulse
            if (Boost.LOOK.equals(objects.get(i).getLook())) {
                objectViews.get(i).setOpacity(0.8 + 0.2 * Math.sin(time * 8));
            }
        }
    }

    // object picture
    private ImageView createObjectView(TrackObject object) {
        String look = object.getLook();
        double angle = object.getDirection();
        // size when turned
        boolean sideways = Math.abs(Math.sin(angle)) > 0.5;
        double w = sideways ? object.getHeight() : object.getWidth();
        double h = sideways ? object.getWidth() : object.getHeight();
        ImageView view = OilSpill.LOOK.equals(look)
                ? Images.centered(look, w * OIL_MARGIN, h * OIL_MARGIN)
                : Images.centered(look, w + 2 * MARGIN, h + 2 * MARGIN);
        view.setRotate(Math.toDegrees(angle));
        return view;
    }

    // tire marks
    public void addTireMarks(int playerIndex, Vehicle v) {
        // skid or dirt check
        boolean skidding = (v.isSliding() || v.isSpinning()) && Math.abs(v.getSpeed()) > 20;
        boolean dirt = !v.isOnRoad() && Math.abs(v.getSpeed()) > 20;
        if (v.isRespawning() || !(skidding || dirt)) {
            lastWheels[playerIndex] = null;
            return;
        }
        // rear wheel positions
        double cos = Math.cos(v.getHeading());
        double sin = Math.sin(v.getHeading());
        double back = -v.getLength() * 0.3;
        double side = v.getWidth() < 15 ? 0 : v.getWidth() * 0.38;
        double[] wheels = {
                v.getX() + back * cos + side * sin, v.getY() + back * sin - side * cos,
                v.getX() + back * cos - side * sin, v.getY() + back * sin + side * cos};

        // draw mark lines
        double[] last = lastWheels[playerIndex];
        if (last != null && Math.hypot(wheels[0] - last[0], wheels[1] - last[1]) < 25) {
            marks.setStroke(skidding ? Color.rgb(20, 20, 20, 0.38) : Color.rgb(92, 66, 38, 0.33));
            marks.setLineWidth(3);
            marks.strokeLine(last[0], last[1], wheels[0], wheels[1]);
            marks.strokeLine(last[2], last[3], wheels[2], wheels[3]);
        }
        lastWheels[playerIndex] = wheels;
    }

    // checkpoint layer
    private void createCheckpointLayer() {
        for (Checkpoint checkpoint : track.getCheckpoints()) {
            addDebugGate(checkpoint, "CP " + (checkpoint.getIndex() + 1), Color.web("#ffeb3b"));
        }
        addDebugGate(track.getFinishLine(), "FINISH", Color.web("#00e5ff"));
        checkpointLayer.setVisible(false);
        root.getChildren().add(checkpointLayer);
    }

    // debug gate box
    private void addDebugGate(Checkpoint gate, String label, Color color) {
        // gate rectangle
        Rectangle rectangle = new Rectangle(gate.getLeft(), gate.getTop(), gate.getWidth(), gate.getHeight());
        rectangle.setFill(Color.color(color.getRed(), color.getGreen(), color.getBlue(), 0.3));
        rectangle.setStroke(color);
        rectangle.setStrokeWidth(2);
        rectangle.getStrokeDashArray().addAll(6.0, 4.0);

        // gate text
        Text text = new Text(gate.getX() - 18, gate.getY() + 4, label);
        text.setFont(Font.font("System", FontWeight.BOLD, 13));
        text.setFill(Color.BLACK);
        text.setStroke(color);
        text.setStrokeWidth(0.5);
        checkpointLayer.getChildren().addAll(rectangle, text);
    }
}
