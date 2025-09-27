import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Rectangle;
import javafx.geometry.Bounds;
import javafx.util.Duration;

import java.security.Key;

public class Bullet extends ImageView {
    private Rectangle hitBox;
    private Timeline fireBulletForPlayer;
    private Timeline fireBulletForEnemy;



    public Bullet(double x, double y) {
        Image image = new Image(getClass().getResource("bullet.jpg").toExternalForm());
        setImage(image);
        setFitWidth(10);
        setFitHeight(20);
        setLayoutX(x);
        setLayoutY(y);
        hitBox = new Rectangle(10, 20);
        hitBox.setVisible(false);
    }

    public double getCenterX() {
        return getLayoutX() + getFitWidth() / 2;
    }

    public double getCenterY() {
        return getLayoutY() + getFitHeight() / 2;
    }

    public double getRadius() {
        return Math.min(getFitWidth(), getFitHeight()) / 5;  // You can tune 2.5 to suit bullet shape
    }




    public Timeline getFireBulletForPlayer(){
        return fireBulletForPlayer;
    }
    public Timeline getFireBulletForEnemy(){
        return fireBulletForEnemy;
    }
    public Bounds getHitBoxBounds(){
      hitBox.setLayoutX(this.getLayoutX() + this.getFitWidth() / 2 - hitBox.getWidth());
      hitBox.setLayoutY(this.getLayoutY() + this.getFitHeight() / 2 - hitBox.getHeight());
      return hitBox.getBoundsInParent();
    }
    public void move(AnchorPane root) {
        root.getChildren().add(this);
        SoundManager.playPlayerFireSound();
        fireBulletForPlayer = new Timeline(new KeyFrame(Duration.millis(10), e -> {
            this.setLayoutY(this.getLayoutY() - 5);
        }));
        fireBulletForPlayer.setCycleCount(Animation.INDEFINITE);
        fireBulletForPlayer.play();
    }
    public void moveForEnemy(double speedMultiplier) {
        SoundManager.playEnemyFireSound();
        fireBulletForEnemy = new Timeline(new KeyFrame(Duration.millis(16 / speedMultiplier), event -> {
            this.setLayoutY(this.getLayoutY() + 5);
        }));
        fireBulletForEnemy.setCycleCount(Animation.INDEFINITE);
        fireBulletForEnemy.play();

    }
}