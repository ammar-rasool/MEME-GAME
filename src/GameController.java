import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Bounds;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;

import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;
import java.util.ArrayList;
import java.util.Objects;
import java.util.ResourceBundle;

import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.Robot;
public class GameController implements Initializable {
    @FXML
    private AnchorPane root;
    @FXML
    private ImageView backgroundImage;
    @FXML
    private Button pauseButton;
    @FXML
    private StackPane pauseOverlay;
    @FXML
    private ImageView pauseBackgroundImage;
    @FXML
    private Label resume;
    @FXML
    private Label restart;
    @FXML
    private Label mainMenu;
    @FXML
    private StackPane gameOverOverlay;
    @FXML
    private Label mainMenu2;
    @FXML
    private ImageView hp1;
    @FXML
    private ImageView hp2;
    @FXML
    private ImageView hp3;
    @FXML
    private VBox levelCompleteDisplayContainer;
    @FXML
    private Label level;
    @FXML
    private Label score;
    @FXML
    private Label displayPlayerScore;
    @FXML
    private StackPane nameEntryContainer;
    @FXML
    private TextField enterName;
    @FXML
    private Button submitName;
    @FXML
    private Label congratsMessage;
    //Fields
    private LevelManager levelManager;
    private Player player;
    private Stage stage;
    private double savedPlayerX;
    private double savedPlayerY;
    private ArrayList<Chicken> enemies;
    private ArrayList<Timeline> allTimelines;
    private Point savedMouseLocation;
    private ArrayList<ImageView> healths;
    private int tempScore;
    private Boss boss;
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        nameEntryContainer.setVisible(true);

        levelManager = new LevelManager();
        backgroundImage.fitWidthProperty().bind(root.widthProperty());
        backgroundImage.fitHeightProperty().bind(root.heightProperty());
        roundEdges((ImageView) pauseOverlay.getChildren().getFirst());
        roundEdges((ImageView) gameOverOverlay.getChildren().getFirst());
        roundEdges((ImageView) nameEntryContainer.getChildren().getFirst());
        setupInteractiveLabel(resume);
        setupInteractiveLabel(restart);
        setupInteractiveLabel(mainMenu);
        setupInteractiveLabel(mainMenu2);
        allTimelines = new ArrayList<>();




    }

    @FXML
    private void handleSubmitButton(MouseEvent event) {

        String name = enterName.getText().trim();
        if(name.isEmpty()){
            name = "PLAYER";
        }
        nameEntryContainer.setVisible(false);
        if(player == null){
            player = new Player(name);
        }
        else{
            player.resetLives();
            player.resetScore();
        }
        event.consume();

        setGame();
    }



    private void setGame(){
        savedMouseLocation = MouseInfo.getPointerInfo().getLocation(); // pahla mouse pointer ki purani location lo
        savedMouseLocation.x = 800; //uske x ko overwrite karo
        savedMouseLocation.y = 700; // uske y ko overwrite karo
        setPointerToPreviousLocation();
        fireESCButton();
        root.getChildren().add(player);
        player.enableControl(root);
        enemies = new ArrayList<>();
        healths = new ArrayList<>();
        healths.add(hp1);
        healths.add(hp2);
        healths.add(hp3);
        for(ImageView health : healths){
            health.setVisible(true);
        }
        score.setText("SCORE: " + player.getScore());
        root.getScene().setCursor(Cursor.NONE);
        setupLevel(levelManager);
    }
    private void setupLevel(LevelManager levelManager) {
        if (levelManager.getCurrentLevel() == 5) {
            SoundManager.bossBGSound.play();
            boss = new Boss();
            boss.start(root);

            Timeline bossLevelLoop = new Timeline(new KeyFrame(Duration.millis(16), e -> {
                if (boss != null) {
                    // Move all boss bullets and remove the ones that are off-screen
                    ArrayList<BossBullet> bullets = boss.getBullets();
                    for (int i = bullets.size() - 1; i >= 0; i--) {
                        BossBullet bullet = bullets.get(i);
                        bullet.move(); // Tell the bullet to move
                        bossBulletPlayerCollision();
                        playerBulletBossCollisions();
                        playerBossCollision();

                        if (bullet.isOffScreen()) {
                            root.getChildren().remove(bullet);
                            bullets.remove(i);
                        }
                    }
                }
                if (boss != null && boss.getHealth() <= 0) { // Check if boss is not null before accessing health
                    bossDefeated();
                }
            }));
            bossLevelLoop.setCycleCount(Timeline.INDEFINITE);
            bossLevelLoop.play();
            allTimelines.add(bossLevelLoop);
        }

        else{
            int totalChickens = 10 * levelManager.getCurrentLevel();

            double speedMultiplier = 0.0;
            Image image = null;
            switch(levelManager.getCurrentLevel()){
                case 1:
                    speedMultiplier = 1.0;
                    SoundManager.enemy1EntrySound.play();
                    image = new Image("enemyLevelOne.png");
                    break;
                case 2:
                    speedMultiplier = 1.2;
                    SoundManager.enemy2EntrySound.play();
                    image = new Image("enemyLevelTwo.png");
                    break;
                case 3:
                    speedMultiplier = 1.5;
                    SoundManager.enemy3EntrySound.play();
                    image = new Image("enemyLevelThree.png");
                    break;
                case 4:
                    speedMultiplier = 2.0;
                    SoundManager.enemy4EntrySound.play();
                    image = new Image("enemyLevelFour.png");
                    break;
                default:
                    speedMultiplier = 0;
                    break;
            }
            // Create enemies with level-specific settings

            for (int i = 0; i < totalChickens; i++) {
                Chicken chicken = new Chicken(image, speedMultiplier);
                enemies.add(chicken);
                root.getChildren().add(chicken);
                chicken.move(i, root, totalChickens);
            }
            Timeline gameLoop = new Timeline(new KeyFrame(Duration.millis(16), e -> {
                for(Chicken chicken : enemies){
                    playerEnemyCollisionChecker(chicken);
                    enemyBulletPlayerCollisionChecker(chicken);
                    playerBulletEnemyCollisionChecker();
                }
            }));
            gameLoop.setCycleCount(Timeline.INDEFINITE);
            gameLoop.play();


            allTimelines.add(gameLoop);
        }
    }

    private void playerBulletBossCollisions() {
        // Check player bullets hitting boss
        if (player != null && boss != null) {
            for (int i = 0; i < player.bulletList.size(); i++) {
                Bullet bullet = player.bulletList.get(i);
                if (bullet.getHitBoxBounds().intersects(boss.getBoundsInParent())) {
                    SoundManager.explosionSound.play();
                    root.getChildren().remove(bullet);
                    player.bulletList.remove(bullet);
                    boss.takeDamage(10); // Adjust damage as needed
                    player.increaseScore();
                    score.setText("SCORE: " + player.getScore());
                    i--;
                }
            }
        }

        // Check boss bullets hitting player

    }

    private void bossBulletPlayerCollision(){
        if (player == null || !root.getChildren().contains(player) || player.isInvulnerable()) return;

        for (BossBullet bullet : boss.getBullets()) {
            Bounds bulletBounds = bullet.getHitBoxBounds();
            Bounds playerBounds = player.getHitBoxBounds();

            // Calculate actual overlap area
            double overlapX = Math.min(bulletBounds.getMaxX(), playerBounds.getMaxX()) -
                    Math.max(bulletBounds.getMinX(), playerBounds.getMinX());
            double overlapY = Math.min(bulletBounds.getMaxY(), playerBounds.getMaxY()) -
                    Math.max(bulletBounds.getMinY(), playerBounds.getMinY());
            if (overlapX > 2 && overlapY > 2) {
                // Handle player hit
                SoundManager.playPlayerHitSound();
                root.getChildren().remove(bullet);
                boss.getBullets().remove(bullet);
                healths.getLast().setVisible(false);
                healths.remove(healths.getLast());

                player.loseLife();
                player.decreaseScore();
                score.setText("SCORE: " + player.getScore());
                Player tempPlayer = player; // Store reference
                if (tempPlayer.hasLivesRemaining()) {
                    player = null;
                    respawnPlayer(tempPlayer);
                } else {    // Game over when all lives are lost
                    root.getChildren().remove(player);
                    player.disableControl(root);
                    tempScore = player.getScore();
                    player = null;
                    SoundManager.gameOverSound.play();
                    gameOver();
                }
                break;
            }
        }
    }

    private void playerBossCollision(){
        if (boss == null || player == null || !root.getChildren().contains(player) || player.isInvulnerable()) return;
        if (player.getHitBoxBounds().intersects(boss.getBoundsInParent())) {
            if(boss.getHealth() == 10){
                boss.takeDamage(10);
                healths.getLast().setVisible(false);
                healths.remove(healths.getLast());
                player.loseLife();
                player.decreaseScore();
                score.setText("SCORE: " + player.getScore());
                Player tempPlayer = player; // Store reference
                player = null;
                if (tempPlayer.hasLivesRemaining()) {
                    respawnPlayer(tempPlayer);
                }
               bossDefeated();

            }else{
                boss.takeDamage(10);
                healths.getLast().setVisible(false);
                healths.remove(healths.getLast());
                player.loseLife();
                player.decreaseScore();
                score.setText("SCORE: " + player.getScore());
                Player tempPlayer = player; // Store reference
                player = null;
                if (tempPlayer.hasLivesRemaining()) {
                    respawnPlayer(tempPlayer);
                } else {
                    // Game over when all lives are lost
                    root.getChildren().remove(player);
                    player.disableControl(root);
                    tempScore = player.getScore();
                    player = null;
                    SoundManager.gameOverSound.play();
                    gameOver();
                }
            }

        }
    }

    private void bossDefeated() {
        // Clean up boss
        boss.stopAllTimelines();
        for (BossBullet bullet : boss.getBullets()) {
            root.getChildren().remove(bullet);
        }
        boss.getBullets().clear();
        root.getChildren().remove(boss);
        root.getChildren().remove(boss.getHealthBar());
        boss = null;


        // Show victory message
        level.setText("BOSS DEFEATED!!! YOU WON!!!");
        congratsMessage.setVisible(false);
        levelCompleteDisplayContainer.setVisible(true);

        SoundManager.victorySound.play();
        Timeline victoryTimer = new Timeline(new KeyFrame(Duration.seconds(4), e -> {
            levelCompleteDisplayContainer.setVisible(false);
        }));
        tempScore = player.getScore();
        victoryTimer.play();

        gameOver();
        allTimelines.add(victoryTimer);
    }

    private void enemyBulletPlayerCollisionChecker(Chicken chicken) {
        if (player == null || !root.getChildren().contains(player) || player.isInvulnerable()) return;

        for (Bullet b : chicken.getBullets()) {
            double dx = b.getCenterX() - player.getCenterX();
            double dy = b.getCenterY() - player.getCenterY();
            double distance = Math.sqrt(dx * dx + dy * dy);
            if (distance < (b.getRadius() + player.getRadius())) {
                SoundManager.playPlayerHitSound();
                root.getChildren().remove(b);
                chicken.getBullets().remove(b);
                healths.getLast().setVisible(false);
                healths.remove(healths.getLast());

                player.loseLife();
                player.decreaseScore();
                score.setText("SCORE: " + player.getScore());
                Player tempPlayer = player; // Store reference
                if (tempPlayer.hasLivesRemaining()) {
                    player = null;
                    respawnPlayer(tempPlayer);
                } else {
                    // Game over when all lives are lost
                    root.getChildren().remove(player);
                    player.disableControl(root);
                    tempScore = player.getScore();
                    player = null;
                    SoundManager.gameOverSound.play();
                    gameOver();
                }
                break;
            }
        }
    }


    private void playerEnemyCollisionChecker(Chicken enemy) {
        if (player == null || !root.getChildren().contains(player) || player.isInvulnerable()) return;

        if (enemies.contains(enemy)) {
            double dx = enemy.getCenterX() - player.getCenterX();
            double dy = enemy.getCenterY() - player.getCenterY();
            double distance = Math.sqrt(dx * dx + dy * dy);
            if (distance < (enemy.getRadius() + player.getRadius())) {
                root.getChildren().remove(enemy);
                enemy.disableControl();
                enemies.remove(enemy);
                healths.getLast().setVisible(false);
                healths.remove(healths.getLast());
                player.loseLife();
                player.decreaseScore();
                score.setText("SCORE: " + player.getScore());
                Player tempPlayer = player; // Store reference
                player = null;
                if (tempPlayer.hasLivesRemaining()) {
                    respawnPlayer(tempPlayer);
                } else {
                    // Game over when all lives are lost
                    root.getChildren().remove(player);
                    player.disableControl(root);
                    tempScore = player.getScore();
                    player = null;
                    SoundManager.gameOverSound.play();
                    gameOver();
                }
            }
        }
    }

    private void playerBulletEnemyCollisionChecker(){ //Har bullet jo bullet ki array list main hai usse check karta ka

        if (player == null) return;


        for (int i = player.bulletList.size() - 1; i >= 0; i--) {
            Bullet bullet = player.bulletList.get(i);
            Bounds bulletBounds = bullet.getHitBoxBounds();


            for (int j = enemies.size() - 1; j >= 0; j--) {
                Chicken enemy = enemies.get(j);
                Bounds enemyBounds = enemy.getBoundsInParent();


                if (bulletBounds.intersects(enemyBounds)) {
                   SoundManager.explosionSound.play();
                    root.getChildren().removeAll(bullet, enemy);
                    enemy.disableControl();
                    enemies.remove(j);
                    player.bulletList.remove(i);


                    player.increaseScore();
                    score.setText("SCORE: " + player.getScore());


                    break;
                }
            }
        }

        // Level complete check
        if (enemies.isEmpty()) {
            levelComplete();
        }
    }

    private void levelComplete(){
        // Stop all timelines
        for (Timeline timeline : allTimelines) {
            timeline.stop();
        }
        allTimelines.clear();

        // Clear bullets
        if (player != null) {
            for(Bullet b : player.getBullets()) {
                root.getChildren().remove(b);
            }
            player.getBullets().clear();
        }
        if (levelManager.isLastLevel()) {
            gameOver();
        } else {
            showLevelCompleteMessage();
        }
    }

    private void showLevelCompleteMessage(){
        switch(levelManager.getCurrentLevel()){
            case 1:
                level.setText("LEVEL 1");
                break;
            case 2:
                level.setText("LEVEL 2");
                break;
            case 3:
                level.setText("LEVEL 3");
                break;
            case 4:
                level.setText("LEVEL 4");
        }
        levelCompleteDisplayContainer.setVisible(true);
        levelManager.nextLevel();
        Timeline nextLevelTimer = new Timeline(new KeyFrame(Duration.seconds(4), e -> {
            levelCompleteDisplayContainer.setVisible(false);
            setupLevel(levelManager);
        }));
        nextLevelTimer.play();
        allTimelines.add(nextLevelTimer);

    }

    private void respawnPlayer(Player playerToRespawn) {
        savedMouseLocation = MouseInfo.getPointerInfo().getLocation();
        for (Bullet b : playerToRespawn.getBullets()) {
            root.getChildren().remove(b);
        }
        playerToRespawn.getBullets().clear();

        // Make player temporarily invisible
        playerToRespawn.setVisible(false);
        playerToRespawn.disableControl(root);

        // Set up respawn after delay
        Timeline respawnTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            savedMouseLocation.x = 800;
            savedMouseLocation.y = 700;
            playerToRespawn.resetPosition();
            playerToRespawn.setVisible(true);
            player = playerToRespawn;
            player.enableControl(root);
            setPointerToPreviousLocation();
            // Make player invulnerable for a short time after respawn
            player.setInvulnerable(true); // This will now automatically start blinking
            Timeline invulnerabilityTimeline = new Timeline(new KeyFrame(Duration.seconds(2), ev -> {
                player.setInvulnerable(false); // This will stop blinking
            }));
            invulnerabilityTimeline.play();
            allTimelines.add(invulnerabilityTimeline);
        }));
        respawnTimeline.play();

        allTimelines.add(respawnTimeline);
    }

    @FXML
    private void restart(){
        for (Timeline timeline : allTimelines) {
            timeline.stop();
        }
        allTimelines.clear();

        if (player != null) {
            player.stopBlinking(); // This will stop any active blinking
            root.getChildren().remove(player);
            for(Bullet b : player.getBullets()){
                root.getChildren().remove(b);
            }
            if (player.getBullets() != null) {
                player.getBullets().clear();
            }
        }

        for (Chicken e : enemies) {
            root.getChildren().remove(e);
            e.getMoveTimeLine().stop();
            for(Bullet b : e.getBullets()){
                root.getChildren().remove(b);
            }
            e.getBullets().clear();
        }

        for (ImageView health : healths){
            health.setEffect(null);
            root.getChildren().remove(health);
        }
        healths.clear();
        score.setEffect(null);
        levelCompleteDisplayContainer.setEffect(null);
        backgroundImage.setEffect(null);
        pauseOverlay.setVisible(false);
        gameOverOverlay.setVisible(false);
        levelCompleteDisplayContainer.setVisible(false);
        levelManager.reset();
        nameEntryContainer.setVisible(true);
        root.getScene().setCursor(Cursor.DEFAULT);

//        player = new Player(name);
        player = null;

//        setGame();

    }


    private void pause(){
        savedMouseLocation = MouseInfo.getPointerInfo().getLocation();
        for(Timeline timeline : allTimelines){
            timeline.pause();
        } //sare timelines ko roka taka game pause hona ka effect aa saka

        if(boss != null){
            boss.pauseAllTimelines();
            boss.setVisible(!boss.getBoundsInParent().intersects(pauseBackgroundImage.getBoundsInParent()));
            for (BossBullet bullet : boss.getBullets()){
                bullet.setVisible(!bullet.getBoundsInParent().intersects(pauseBackgroundImage.getBoundsInParent()));
            }
        }
        if(player != null && root.getChildren().contains(player)) {
            savedPlayerX = player.getLayoutX();
            savedPlayerY = player.getLayoutY();
            if(player.blinkTimeline != null) {
                player.blinkTimeline.pause(); // Pause blinking animation
            }
            player.disableControl(root);//player ki saari movement rok di hai
            for (Bullet b : player.getBullets()){
                if(root.getChildren().contains(b)){
                    b.getFireBulletForPlayer().pause();
                }
            }
        }

        for(Chicken enemy : enemies){
            if(root.getChildren().contains(enemy)){
                enemy.disableTimelines();
                for(Bullet b : enemy.getBullets()){
                    if(root.getChildren().contains(b)){
                        b.getFireBulletForEnemy().pause();
                    }
                }
            }
        }

        //Ye is liye taka jab player center main ho aur koi escape daba de to player pause menu ka uper na ajaye
        if(player != null){
            player.setVisible(!player.getBoundsInParent().intersects(pauseBackgroundImage.getBoundsInParent()));
            for (Bullet b : player.getBullets()){
                b.setVisible(!b.getHitBoxBounds().intersects(pauseBackgroundImage.getBoundsInParent()));
            }
        }
        for(Chicken enemy : enemies){ //Ye is liye taka jab enemy bullets center main ho aur koi escape daba de to player pause menu ka uper na ajaye
            for (Bullet b : enemy.getBullets()){
                b.setVisible(!b.getHitBoxBounds().intersects(pauseBackgroundImage.getBoundsInParent()));
            }
        }
        root.getScene().setCursor(Cursor.DEFAULT);
    }
    @FXML
    private void play(MouseEvent mouseEvent){
        if(mouseEvent.getButton() == MouseButton.PRIMARY && mouseEvent.getClickCount() == 1){
            pauseOverlay.setVisible(false);
            root.getScene().setCursor(Cursor.NONE);
            for(Timeline timeline : allTimelines){ //main timeline ko set karne ka liye
                if(timeline.getStatus() == Animation.Status.PAUSED){
                    timeline.play();
                }
            }
            if(player != null && root.getChildren().contains(player)) {
                player.setLayoutX(savedPlayerX);
                player.setLayoutY(savedPlayerY);
                setPointerToPreviousLocation();
                if(player.isInvulnerable() && player.blinkTimeline != null) {
                    player.blinkTimeline.play(); // Resume blinking if invulnerable
                }
                this.player.setVisible(true);
                player.enableControl(root);
                for (Bullet b : player.getBullets()){
                    if(root.getChildren().contains(b)){
                        b.setVisible(true);
                        b.getFireBulletForPlayer().play();
                    }
                }
            }

            if (boss != null){
                boss.playAllTimelines();
            }

            for(Chicken enemy : enemies){  //Wo enemies jo mojood hain unke timelines wapis chalata
                if(root.getChildren().contains(enemy)){
                    enemy.enableTimelines();
                    for(Bullet b : enemy.getBullets()){
                        if(root.getChildren().contains(b)){
                            b.setVisible(true);
                            b.getFireBulletForEnemy().play();
                        }
                    }
                }
            }

            backgroundImage.setEffect(null);
            player.setEffect(null);
            for(Chicken e : enemies){
                e.setEffect(null);
                for (Bullet b : e.getBullets()){
                    b.setEffect(null);
                }
            }
            for(Bullet b : player.getBullets()){
                b.setEffect(null);
            }
            for(ImageView health : healths){
                health.setEffect(null);
            }
            for(BossBullet b : boss.getBullets()){
                b.setEffect(null);
            }
            boss.setEffect(null);
            levelCompleteDisplayContainer.setEffect(null);
            score.setEffect(null);



        }

    }
    private void setPointerToPreviousLocation(){
        if (savedMouseLocation != null) {
            try {
                Robot robot = new Robot();
                robot.mouseMove(savedMouseLocation.x, savedMouseLocation.y);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        Timeline delayCursorHide = new Timeline(new KeyFrame(Duration.seconds(0.1), ev -> {
            root.getScene().setCursor(Cursor.NONE);
        }));
        delayCursorHide.play();
    }

    private void fireESCButton(){
        Platform.runLater(() -> { //Ye GUI load hone ka baad apne andar ka method chalata
            root.getScene().setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ESCAPE) { //Ye check krta agar escape dabaya hai tab hi jo back button mainay banaya aur @FXML se connect kiya wo trigger ho jae
                    event.consume(); //Pahla escape kha jata hai kiyunka pahla escape by default javafx main screen size chota karne ka liye hai
                    pauseButton.fire(); //us pause button ko trigger krta taka uske against jo method save hai wo chal saka
                }
            });
        });
    }

    @FXML
    private void changeToPauseMenu(){
        pause();
        GaussianBlur blur = new GaussianBlur(10);
        for (var node : root.getChildren()) { // Sirf Player aur background ko blur krta
            if (node == backgroundImage || (node == player && player != null)) {
                node.setEffect(blur);
            }
        }
        for (Chicken e : enemies){ //jitna bhi enemies unko blur krta
            e.setEffect(blur);
            for (Bullet b : e.getBullets()){ // Enemies ka bullets ko blur
                b.setEffect(blur);
            }
        }
        if(player != null){
            for (Bullet b : player.getBullets()){
                b.setEffect(blur);
            }
        }
        if(boss != null){
            boss.setEffect(blur);
            for(BossBullet bullet : boss.getBullets()){
                bullet.setEffect(blur);
            }
            boss.getHealthBar().setEffect(blur);
        }
        for(ImageView health : healths){
            health.setEffect(blur);
        }
        score.setEffect(blur);

        levelCompleteDisplayContainer.setEffect(blur);
        pauseOverlay.setVisible(true);
        pauseOverlay.toFront();
    }

    private void gameOver(){
        pause();
        GaussianBlur blur = new GaussianBlur(10);
        for (var node : root.getChildren()) { // Sirf Player aur background ko blur krta
            if (node == backgroundImage || (node == player && player != null)) {
                node.setEffect(blur);
            }
        }
        for (Chicken e : enemies){ //jitna bhi enemies unko blur krta
            e.setEffect(blur);
            for (Bullet b : e.getBullets()){ // Enemies ka bullets ko blur
                b.setEffect(blur);
            }
        }
        if (boss != null){
            boss.stopAllTimelines();
            boss.setEffect(blur);
            boss.getHealthBar().setEffect(blur);
            for (BossBullet bullet : boss.getBullets()){
                bullet.setEffect(blur);
                bullet.setVisible(!bullet.getHitBoxBounds().intersects(gameOverOverlay.getBoundsInParent()));
            }
        }
        if (player != null){
            for (Bullet b : player.getBullets()){
                b.setEffect(blur);
            }
        }
        for(ImageView health : healths){
            health.setEffect(blur);
        }
        score.setEffect(blur);
        gameOverOverlay.setVisible(true);
        displayPlayerScore.setText("Score: " + tempScore);
        gameOverOverlay.toFront();
    }

    private void roundEdges(ImageView imageView) {
        Rectangle clip = new Rectangle(imageView.getFitWidth(), imageView.getFitHeight());
        clip.setArcWidth(30);
        clip.setArcHeight(30);

        clip.widthProperty().bind(imageView.fitWidthProperty());
        clip.heightProperty().bind(imageView.fitHeightProperty());

        imageView.setClip(clip);
    }

    private void setupInteractiveLabel(Label label) {
        label.setOnMouseEntered(e -> scaleLabel(label, 1.1));
        label.setOnMouseExited(e -> scaleLabel(label, 1.0));
        label.setOnMousePressed(e -> scaleLabel(label, 0.95));
        label.setOnMouseReleased(e -> scaleLabel(label, 1.1));
        label.setStyle("-fx-cursor: hand;");
    }

    private void scaleLabel(Label label, double scale) {
        label.setScaleX(scale);
        label.setScaleY(scale);
    }

    public void setBackgroundImage(Image image){
        backgroundImage.setImage(image);
    }

    @FXML
    private void changeSceneToMenu(MouseEvent e) {
        if(e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 1){
            javafx.animation.FadeTransition fadeOut = new javafx.animation.FadeTransition(javafx.util.Duration.seconds(1), root);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);

            fadeOut.setOnFinished(event -> {
                try {
                    Parent gameRoot = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("MenuLayout.fxml")));
                    stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
                    Scene scene = stage.getScene();

                    scene.setRoot(gameRoot);
                    stage.setFullScreenExitHint("");

                    javafx.animation.FadeTransition fadeIn = new javafx.animation.FadeTransition(javafx.util.Duration.seconds(1), gameRoot);
                    fadeIn.setFromValue(0.0);
                    fadeIn.setToValue(1.0);
                    fadeIn.play();

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            fadeOut.play();
        }

    }
}

