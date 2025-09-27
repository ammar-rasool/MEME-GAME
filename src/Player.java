import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Bounds;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;

public class Player extends ImageView{
    private int score;
    private Timeline fireTimeline;
    private Rectangle hitBox;
    public ArrayList<Bullet> bulletList;
    private int lives; // Track remaining lives
    private boolean isInvulnerable = false; // For temporary invulnerability after respawn
    public Timeline blinkTimeline;
    private String name;



    Player(String name){
        Image image = new Image("player.png");


        this.setImage(image);
        this.setFitWidth(450);
        this.setFitHeight(250);
        resetPosition();
        bulletList = new ArrayList<>();
        lives = 3;
        hitBox = new Rectangle(100, 50);
        hitBox.setVisible(false);

        score = 0;
        this.name = name;

    }

    // Returns the X coordinate of the center of the player
    public double getCenterX() {
        return getLayoutX() + getFitWidth() / 2;
    }

    // Returns the Y coordinate of the center of the player
    public double getCenterY() {
        return getLayoutY() + getFitHeight() / 2;
    }

    // Approximates a circular radius for the player
    public double getRadius() {
        return Math.min(getFitWidth(), getFitHeight()) / 5; // You can adjust 2.5 for tighter collision
    }


    public void increaseScore(){
        score = score + 10;
    }
    public void decreaseScore(){
        if(score > 0){
            score = score - 10;
        }
    }
    public void resetScore(){
        score = 0;
    }
    public int getScore(){
        return score;
    }
    public void resetPosition() {
        this.setLayoutX(700); // Center X
        this.setLayoutY(620); // Bottom Y
        if(hitBox == null){
            hitBox = new Rectangle(50, 100);
        }
        hitBox.setLayoutX(getLayoutX() + (getFitWidth() - hitBox.getWidth())/2);
        hitBox.setLayoutY(getLayoutY() + (getFitHeight() - hitBox.getHeight())/2);
    }

    public void loseLife() {
        lives--;
    }

    public boolean hasLivesRemaining() {
        return lives > 0;
    }

    public void resetLives() {
        lives = 3;
    }

    public boolean isInvulnerable() {
        return isInvulnerable;
    }



    public void setInvulnerable(boolean invulnerable) {
        isInvulnerable = invulnerable;
        if (invulnerable) {
           startBlinking();
        } else {
            stopBlinking();
        }
    }
    public void startBlinking() {
        stopBlinking();
        blinkTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(opacityProperty(), 1.0)),
                new KeyFrame(Duration.millis(250), new KeyValue(opacityProperty(), 0.3)),
                new KeyFrame(Duration.millis(500), new KeyValue(opacityProperty(), 1.0))
        );
        blinkTimeline.setCycleCount(Timeline.INDEFINITE);
        blinkTimeline.play();
    }

    public void stopBlinking() {
        if (blinkTimeline != null) {
            blinkTimeline.stop();
            blinkTimeline = null;
            this.setVisible(true); // Ensure player is visible when blinking stops
        }
    }


    public ArrayList<Bullet> getBullets(){
        return bulletList;
    }

    public Bounds getHitBoxBounds(){
        hitBox.setLayoutX(getLayoutX() + (getFitWidth() - hitBox.getWidth())/2);
        hitBox.setLayoutY(getLayoutY() + (getFitHeight() - hitBox.getHeight())/2);
        return hitBox.getBoundsInParent();
    }


    public void move(AnchorPane root){
        root.setOnMouseMoved(e -> {
            this.setLayoutX(e.getX() - this.getFitWidth() / 2);
            this.setLayoutY(e.getY() - this.getFitHeight() / 2);
            hitBox.setLayoutX(getLayoutX() + (getFitWidth() - hitBox.getWidth())/2);
            hitBox.setLayoutY(getLayoutY() + (getFitHeight() - hitBox.getHeight())/2);
        });

        root.setOnMouseDragged(e -> {
            this.setLayoutX(e.getX() - this.getFitWidth() / 2);
            this.setLayoutY(e.getY() - this.getFitHeight() / 2);
            hitBox.setLayoutX(getLayoutX() + (getFitWidth() - hitBox.getWidth())/2);
            hitBox.setLayoutY(getLayoutY() + (getFitHeight() - hitBox.getHeight())/2);
        });

    }

    public void enableControl(AnchorPane root) {
        this.move(root);

        root.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                fireSingleBullet(root);
            }

        });

        root.setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.PRIMARY){
                startFiring(root);
            }
        });


        root.setOnMouseReleased(e -> {
            stopFiring();
        });

    }

    private void startFiring(AnchorPane root) {
        if (fireTimeline == null || fireTimeline.getStatus() == Animation.Status.STOPPED) {
            fireTimeline = new Timeline(new KeyFrame(Duration.millis(200), e -> fireSingleBullet(root)));
            fireTimeline.setCycleCount(Animation.INDEFINITE);
            fireTimeline.play();
        }
    }

    private void stopFiring() {
        if (fireTimeline != null) {
            fireTimeline.stop();
        }

    }

    public void disableControl(AnchorPane root){
        stopFiring();
        root.setOnMouseClicked(null);
        root.setOnMousePressed(null);
        root.setOnMouseReleased(null);
        root.setOnMouseMoved(null);
        root.setOnMouseDragged(null);
    }

    private Bullet bullet() {
        Bullet bullet = new Bullet(this.getLayoutX() + this.getFitWidth() / 2 - 10 , this.getLayoutY() + 50);
        bulletList.add(bullet);
        return bullet;
    }

    private void fireSingleBullet(AnchorPane root){
        Bullet bullet = bullet();
        bullet.move(root);
        if (bullet.getLayoutY() < -20) {
            root.getChildren().remove(bullet);
            bulletList.remove(bullet);
        }
    }

}

