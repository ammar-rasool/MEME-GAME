
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Bounds;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Random;


public class Boss extends ImageView {
    private Timeline movementTimeline;
    private Timeline starShootingTimeline;
    private Timeline normalShootingTimeline;
    private Timeline shootingTimeline;
    private ArrayList<BossBullet> bullets;
    private Rectangle healthBar;
    private int health = 300;
    private final int maxHealth = 300;
    private final double healthBarMaxWidth = 500;
//    private Rectangle hitBox;

    private int dx;
    private int dy;
    private Random random = new Random();


    public Boss() {
        setImage(new Image("boss.png"));
        setFitWidth(200);
        setFitHeight(200);
        setX(800 - getFitWidth() / 2);
        setY(150); // Start at fixed Y position

        bullets = new ArrayList<>();
        dx = 5;
        dy = 5;

        healthBar = new Rectangle(healthBarMaxWidth, 20);
        healthBar.setFill(Color.GREEN);
        updateHealthBar();
    }

    public void start(AnchorPane root) {

        root.getChildren().addAll(this, healthBar);
        healthBar.setX((root.getWidth() - healthBarMaxWidth) / 2);
        healthBar.setY(20);

        // Simple random movement
        movementTimeline = new Timeline(new KeyFrame(Duration.millis(16), e -> {

            double newX = getX() + dx;
            double newY = getY() + dy;

            // Bounce on left or right wall
            if (newX <= 0 || newX >= root.getWidth() - getFitWidth()) {
                dx *= -1; // Invert horizontal direction
                newX = Math.max(0, Math.min(newX, root.getWidth() - getFitWidth())); // Clamp
                dy += (int) ((random.nextDouble() - 0.5) * 0.5);
            }

            // Bounce on top or bottom wall
            if (newY <= 0 || newY >= root.getHeight() - getFitHeight()) {
                dy *= -1; // Invert vertical direction
                newY = Math.max(0, Math.min(newY, root.getHeight() - getFitHeight())); // Clamp
                dx += (int) ((random.nextDouble() - 0.5) * 0.5);
            }

            setX(newX);
            setY(newY);
        }));
        movementTimeline.setCycleCount(Timeline.INDEFINITE);
        movementTimeline.play();

        shootingTimeline = new Timeline(new KeyFrame(Duration.seconds(4), event -> {
            shooting(root);
        }));
        shootingTimeline.setCycleCount(Animation.INDEFINITE);
        shootingTimeline.play();


    }


    private void shooting(AnchorPane root) {
        // First: normal shooting timeline
        normalShootingTimeline = new Timeline(new KeyFrame(Duration.seconds(0.5), e -> {
            normalShooting(root);
        }));
        normalShootingTimeline.setCycleCount(6);
        normalShootingTimeline.setOnFinished(e -> {
            // After normal shooting ends, start star shooting
            Timeline starShooting = new Timeline(new KeyFrame(Duration.seconds(0.5), ev -> {
                setStarShootingTimeline(root);
            }));
            starShooting.setCycleCount(2);
            starShooting.play();
        });

        normalShootingTimeline.play();
    }

    private void normalShooting(AnchorPane root){
        BossBullet bullet =  new BossBullet(
                getX() + getFitWidth() / 2,
                getY() + getFitHeight(),
                0,  // No X movement
                5,   // Straight down
                root
        );
        bullets.add(bullet);
        root.getChildren().add(bullet);



    }

    private void setStarShootingTimeline(AnchorPane root){
        starShootingTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            BossBullet bullet1 = new BossBullet(
                    getX() + getFitWidth() / 2,
                    getY(),
                    0,  // No X movement
                    -5,   // Straight up
                    root
            );
            BossBullet bullet2 = new BossBullet(
                    getX() + getFitWidth() / 2,
                    getY() + getFitHeight(),
                    0,  // No X movement
                    5,   // Straight down
                    root
            );
            BossBullet bullet3 = new BossBullet(
                    getX() + getFitWidth(),
                    getY() + getFitHeight() / 2,
                    5,  // Right Movement
                    0,   // No Y movement
                    root
            );
            BossBullet bullet4 = new BossBullet(
                    getX(),
                    getY() + getFitHeight() / 2,
                    -5,
                    0,
                    root
            );
            BossBullet bullet5 = new BossBullet(
                    getX() + getFitWidth(),
                    getY(),
                    5,
                    -5,
                    root
            );
            BossBullet bullet6 = new BossBullet(
                    getX() + getFitWidth(),
                    getY() + getFitHeight(),
                    5,
                    5,
                    root
            );
            BossBullet bullet7 = new BossBullet(
                    getX(),
                    getY() + getFitHeight(),
                    -5,
                    5,
                    root
            );
            BossBullet bullet8 = new BossBullet(
                    getX(),
                    getY(),
                    -5,
                    -5,
                    root
            );
            bullets.add(bullet1);
            bullets.add(bullet2);
            bullets.add(bullet3);
            bullets.add(bullet4);
            bullets.add(bullet5);
            bullets.add(bullet6);
            bullets.add(bullet7);
            bullets.add(bullet8);
            root.getChildren().add(bullet1);
            root.getChildren().add(bullet2);
            root.getChildren().add(bullet3);
            root.getChildren().add(bullet4);
            root.getChildren().add(bullet5);
            root.getChildren().add(bullet6);
            root.getChildren().add(bullet7);
            root.getChildren().add(bullet8);

        }));
        starShootingTimeline.play();
    }

    public void takeDamage(int damage) {
        health = Math.max(0, health - damage);
        updateHealthBar();
        if (health == 0) {
            stopAllTimelines();
        }
    }

    private void updateHealthBar() {
        double pct = (double) health / maxHealth;
        healthBar.setWidth(healthBarMaxWidth * pct);
        if (pct > 0.6){
            healthBar.setFill(Color.GREEN);
        }
        else if (pct > 0.3){
            healthBar.setFill(Color.YELLOW);
        }
        else{
            healthBar.setFill(Color.RED);
        }
    }

    public ArrayList<BossBullet> getBullets() {
        return bullets;
    }

    public Rectangle getHealthBar() {
        return healthBar;
    }

    public int getHealth() {
        return health;
    }

    public void stopAllTimelines() {
        if (movementTimeline != null) movementTimeline.stop();
        if (starShootingTimeline != null) starShootingTimeline.stop();
        if (normalShootingTimeline != null) normalShootingTimeline.stop();
        if (shootingTimeline != null) shootingTimeline.stop();
    }

    public void pauseAllTimelines(){
        if (movementTimeline != null) movementTimeline.pause();
        if (starShootingTimeline != null) starShootingTimeline.pause();
        if (normalShootingTimeline != null) normalShootingTimeline.pause();
        if (shootingTimeline != null) shootingTimeline.pause();
    }

    public void playAllTimelines(){
        if (movementTimeline != null) movementTimeline.play();
        if (starShootingTimeline != null) starShootingTimeline.play();
        if (normalShootingTimeline != null) normalShootingTimeline.play();
        if (shootingTimeline != null) shootingTimeline.play();
    }

//    public Bounds getHitBoxBounds(){
//        hitBox.setLayoutX(getLayoutX() + (getFitWidth() - hitBox.getWidth())/2);
//        hitBox.setLayoutY(getLayoutY() + (getFitHeight() - hitBox.getHeight())/2);
//        return hitBox.getBoundsInParent();
//    }
}