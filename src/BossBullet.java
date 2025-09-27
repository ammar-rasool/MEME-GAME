import javafx.geometry.Bounds;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.layout.Pane;

public class BossBullet extends ImageView {

    private double dx; // velocity in X direction
    private double dy; // velocity in Y direction
    private final Rectangle hitBox;
    private AnchorPane root;

    public BossBullet(double startX, double startY, double dx, double dy, AnchorPane root) {
        Image image = new Image(getClass().getResource("bullet.jpg").toExternalForm());
        this.setImage(image);
        this.setFitWidth(10);
        this.setFitHeight(20);
        this.setLayoutX(startX);
        this.setLayoutY(startY);
        this.dx = dx;
        this.dy = dy;
        if (dx != 0) { // Horizontal bullet
            hitBox = new Rectangle(16, 8); // Wider than tall
        } else { // Vertical bullet
            hitBox = new Rectangle(8, 16); // Taller than wide
        }
        hitBox.setVisible(false);
        root.getChildren().addAll(this, hitBox);
        this.root = root;

    }


    protected void move() {
        setLayoutX(getLayoutX() + dx);
        setLayoutY(getLayoutY() + dy);

        double offsetX = (getFitWidth() - hitBox.getWidth())/2;
        double offsetY = (getFitHeight() - hitBox.getHeight())/2;

        hitBox.setLayoutX(this.getLayoutX() + offsetX);
        hitBox.setLayoutY(this.getLayoutY() + offsetY);
    }

    public boolean isOffScreen() {
        return getLayoutX() < -getFitWidth() || getLayoutX() > root.getWidth() ||
                getLayoutY() < -getFitHeight() || getLayoutY() > root.getHeight();
    }



    public Bounds getHitBoxBounds(){
        double offsetX = (getFitWidth() - hitBox.getWidth())/2;
        double offsetY = (getFitHeight() - hitBox.getHeight())/2;

        hitBox.setLayoutX(this.getLayoutX() + offsetX);
        hitBox.setLayoutY(this.getLayoutY() + offsetY);
        return hitBox.getBoundsInParent();
    }
}

