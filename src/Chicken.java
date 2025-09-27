import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.util.Duration;

import java.util.ArrayList;

public class Chicken extends ImageView{

    //Timeline controls
    private Timeline moveTimeLine;
    private Timeline randomMoveTimeLine;
    private Timeline returnTimeLine;
    private Timeline fireTimeline;


    //Coordinates and controls
    private boolean hasReachedFormation;
    private boolean isMovingRandomly;
    private double formationX;
    private double formationY;
    private double targetX;
    private double targetY;
    public final int columns = 10;

    //Velocity controls
    private double vX;
    private double vY;
    private final double entrySpeed = 2.0;
    private final double randomMoveSpeed = 1.5;
    private final double randomMoveDuration = 3.0;
    private final double speedMultiplier;
    //Bullets
    private ArrayList<Bullet> bullets;


    public Chicken(Image image, double speedMultiplier){
        this.speedMultiplier = speedMultiplier;
        //Loading chicken Faltu insaan
//        Image image = new Image("chicken.jpg");
        this.setImage(image);

        //Setting size
        this.setFitWidth(150);
        this.setFitHeight(150);


        //Positioning at the start
        this.setX(-getFitWidth());
        this.setY((double) 768 / 2 - 70);
        bullets = new ArrayList<>();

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
        return Math.min(getFitWidth(), getFitHeight()) / 2; // You can adjust 2.5 for tighter collision
    }

    public Timeline getMoveTimeLine(){
        return moveTimeLine;
    }

    public ArrayList<Bullet> getBullets(){
        return bullets;
    }
    public void disableTimelines(){
        if (moveTimeLine != null) moveTimeLine.pause();
        if (fireTimeline != null) fireTimeline.pause();
    }

    public void enableTimelines(){
        moveTimeLine.play();
        fireTimeline.play();
    }

    public void disableControl(){
        moveTimeLine.stop();
        fireTimeline.stop();
    }

    public void shoot(AnchorPane root) {
        if (hasReachedFormation && !isMovingRandomly) {
            Bullet bullet = new Bullet(getX() + getFitWidth() / 2, getY() + getFitHeight());
            bullets.add(bullet);
            root.getChildren().add(bullet);
            bullet.moveForEnemy(speedMultiplier);
            if (bullet.getY() > 920) {
                root.getChildren().remove(bullet);
                bullets.remove(bullet);
            }
        }
    }

    private void startFiring(AnchorPane root) {
        if (fireTimeline == null || fireTimeline.getStatus() == Animation.Status.STOPPED) {
            fireTimeline = new Timeline(new KeyFrame(Duration.seconds( 2 + Math.random() * 2), e -> shoot(root)));
            fireTimeline.setCycleCount(Animation.INDEFINITE);
            fireTimeline.play();
        }
    }

    //Method to set the positions of the chickens
    public void setFormationPosition(double x , double y){

        this.formationX = x;    //base location
        this.formationY = y;
        this.targetX = x;
        this.targetY = y;

        //At the start I am taking the same formation and target positions before formation

    }

    //Method to move the chickens in the formation
    public void move(int index, AnchorPane root, int totalChickens){

        // Set grid spacing
        double spacingX = 160;
        double spacingY = 100;

        // Dynamically calculate max rows from total chickens
        int rows = (int) Math.ceil((double) totalChickens / columns);

        // Calculate actual pane width & height
        double paneWidth = root.getPrefWidth() > 0 ? root.getPrefWidth() : 1600;
        double paneHeight = root.getPrefHeight() > 0 ? root.getPrefHeight() : 900;

        double gridWidth = columns * spacingX;

        double startX = (paneWidth - gridWidth) / 2;
        double startY = (paneHeight * 0.1); // top 10% of screen

        // Which row/column this chicken is in
        int row = index / columns;
        int col = index % columns;

        // Final target coordinates
        double targetX = startX + col * spacingX;
        double targetY = startY + row * spacingY;

        setFormationPosition(targetX, targetY);

        moveTimeLine = new Timeline(new KeyFrame(Duration.millis(16), e -> {
            moveToFormationStep();
        }));
        moveTimeLine.setCycleCount(Timeline.INDEFINITE);
        moveTimeLine.play();
        startFiring(root);

    }

    //Arrival movement step by step
    public void moveToFormationStep(){

        if(hasReachedFormation || isMovingRandomly )return;

        double dx = targetX - getX();
        double dy = targetY - getY();
        double distancePY = Math.sqrt(dx*dx + dy*dy); //  Pythagoras for diagonal movement

        if(distancePY > 5){ //distance is less than 5 than direct snap to the position
            double stepX = (dx/distancePY) *entrySpeed;
            double stepY = (dy/distancePY) *entrySpeed;
            setX(getX()+stepX);
            setY(getY()+stepY);
        }else{
            setX(targetX);
            setY(targetY);
            hasReachedFormation = true;

            if(Math.random() < 0.7){
                startRandomMovement();
            }
        }

    }

    //Method for random Movement once reached in Grid
    public void startRandomMovement(){
        if(!isMovingRandomly && hasReachedFormation){
            isMovingRandomly = true;

            vX = randomMoveSpeed;
            vY = randomMoveSpeed;

            randomMoveTimeLine = new Timeline(new KeyFrame(Duration.millis(16), e->moveRandomlyStep()));
            randomMoveTimeLine.setCycleCount(Timeline.INDEFINITE);
            randomMoveTimeLine.play();
        }

        returnTimeLine = new Timeline(new KeyFrame(Duration.seconds(randomMoveDuration),e->{
            randomMoveTimeLine.stop();
            isMovingRandomly = false;
            hasReachedFormation = false;
            moveTimeLine.play();
        }));
        returnTimeLine.play();
    }

    //Method for Random Movement steps
    public void moveRandomlyStep(){

        setX(getX()+vX);
        setY(getY()+vY);

        double maxKitna = 100;
        if (getX() < formationX - maxKitna || getX() > formationX + maxKitna) vX = -vX;
        if (getY() < formationY - maxKitna || getY() > formationY + maxKitna) vY = -vY;

    }

}
