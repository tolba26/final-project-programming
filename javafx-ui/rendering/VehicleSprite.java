package com.racing;

import javafx.scene.Group;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.transform.Rotate;

// VehicleSprite: draws one vehicle with its flame, lights and crash burst
public class VehicleSprite {

    // fields
    private final Group root = new Group();
    private final Group holder = new Group();
    private final Rotate rotate = new Rotate(0, 0, 0);
    private final ImageView flame;
    private final Group reverseLights = new Group();
    private final ImageView crashBurst;
    private final double burstScale;

    // build sprite
    public VehicleSprite(Vehicle vehicle, int playerIndex) {
        double back = -vehicle.getLength() / 2;
        double side = vehicle.getWidth() / 2;

        // boost flame
        flame = Images.centered("flame");
        flame.setTranslateX(back - 11);
        flame.setVisible(false);

        // reverse lights
        for (double y : new double[]{-side * 0.55, side * 0.55}) {
            ImageView light = Images.centered("reverse");
            light.setTranslateX(back + 1);
            light.setTranslateY(y);
            reverseLights.getChildren().add(light);
        }
        reverseLights.setVisible(false);

        // body group
        Group body = new Group(flame, createBody(vehicle.getType(), playerIndex), reverseLights);
        body.getTransforms().add(rotate);
        holder.getChildren().add(body);
        holder.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.rgb(0, 0, 0, 0.55), 9, 0.15, 3, 4));

        // crash burst
        crashBurst = Images.centered("burst");
        burstScale = (vehicle.getLength() / 2 + 6) / 26;
        crashBurst.setVisible(false);

        // player tag
        ImageView tag = Images.centered("tag_p" + (playerIndex + 1));
        tag.setTranslateY(-30.5);
        root.getChildren().addAll(crashBurst, holder, tag);
    }

    // getter
    public Group getNode() {
        return root;
    }

    // vehicle body picture
    public static ImageView createBody(VehicleType type, int playerIndex) {
        String name = type.name().replace("_", "").toLowerCase();
        return Images.centered(name + "_p" + (playerIndex + 1));
    }

    // update every frame
    public void update(Vehicle vehicle, double time) {
        // car move
        root.setTranslateX(vehicle.getX());
        root.setTranslateY(vehicle.getY());
        // car rotate
        rotate.setAngle(Math.toDegrees(vehicle.getHeading() + vehicle.getVisualWobble()));

        // flame flicker
        flame.setVisible(vehicle.isBoosting());
        if (vehicle.isBoosting()) {
            flame.setScaleX(0.8 + 0.4 * Math.abs(Math.sin(time * 30)));
            flame.setScaleY(0.85 + 0.25 * Math.abs(Math.sin(time * 23)));
        }

        // reverse lights
        reverseLights.setVisible(vehicle.getSpeed() < -1);

        // respawn blink
        boolean visible = !vehicle.isRespawning() || ((int) (time * 10)) % 2 == 0;
        holder.setOpacity(visible ? 1.0 : 0.25);

        // crash burst
        crashBurst.setVisible(vehicle.isCrashFlashing());
        if (vehicle.isCrashFlashing()) {
            crashBurst.setRotate((time * 360) % 360);
            double pulse = burstScale * (0.9 + 0.25 * Math.abs(Math.sin(time * 25)));
            crashBurst.setScaleX(pulse);
            crashBurst.setScaleY(pulse);
        }
    }
}
