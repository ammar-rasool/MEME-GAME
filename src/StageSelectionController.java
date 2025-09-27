import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;

import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

import javafx.scene.layout.StackPane;

import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import java.net.URL;
import java.util.ResourceBundle;

public class StageSelectionController implements Initializable {
    @FXML
    private StackPane root;
    @FXML
    private ImageView background;
    @FXML
    private ImageView image1;
    @FXML
    private ImageView image2;
    @FXML
    private ImageView image3;
    @FXML
    private Label back;
    private Stage stage;
    @Override
    public void initialize(URL location, ResourceBundle resources){
        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());

        roundEdges(image1);
        roundEdges(image2);
        roundEdges(image3);

        setupInteractiveImage(image1);
        setupInteractiveImage(image2);
        setupInteractiveImage(image3);

        setupInteractiveLabel(back);
    }

    private void setupInteractiveImage(ImageView imageView) {
        imageView.setOnMouseEntered(e -> {
            scaleImage(imageView, 1.1);
        });
        imageView.setOnMouseExited(e -> {
            scaleImage(imageView, 1.0);
        });
        imageView.setOnMousePressed(e -> {
            scaleImage(imageView, 0.95);
        });
        imageView.setOnMouseReleased(e -> {
            scaleImage(imageView, 1.1);
        });
        imageView.setStyle("-fx-cursor: hand;");
    }

    private void scaleImage(ImageView imageView, double scale) {
        imageView.setScaleX(scale);
        imageView.setScaleY(scale);
    }

    private void setupInteractiveLabel(Label label) {
        if (label == back){
            label.setOnMouseEntered(e -> {
                scaleLabel(label, 1.1);
                SoundManager.playBackHoverSound();
            });
            label.setOnMouseExited(e -> scaleLabel(label, 1.0));
            label.setOnMousePressed(e -> scaleLabel(label, 0.95));
            label.setOnMouseReleased(e -> scaleLabel(label, 1.1));
        }else{
            label.setOnMouseEntered(e -> scaleLabel(label, 1.1));
            label.setOnMouseExited(e -> scaleLabel(label, 1.0));
            label.setOnMousePressed(e -> scaleLabel(label, 0.95));
            label.setOnMouseReleased(e -> scaleLabel(label, 1.1));
        }
        label.setStyle("-fx-cursor: hand;");
    }

    private void scaleLabel(Label label, double scale) {
        label.setScaleX(scale);
        label.setScaleY(scale);
    }

    @FXML
    private void changeSceneToPlayGame(MouseEvent e) {
        if(e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 1){
            SoundManager.stageSelectionSound.play();
            ImageView clickedImageView = (ImageView) e.getSource();
            Image selectedImage = clickedImageView.getImage();
            javafx.animation.FadeTransition fadeOut = new javafx.animation.FadeTransition(javafx.util.Duration.seconds(1), root);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);

            fadeOut.setOnFinished(event -> {
                try {

                    FXMLLoader loader = new FXMLLoader(getClass().getResource("PlayGame.fxml"));
                    Parent gameRoot = loader.load();
                    GameController gameController = loader.getController();
                    gameController.setBackgroundImage(selectedImage);

                    if(((Node) e.getSource()).getScene().getWindow() != null){
                        stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
                    }
                    Scene scene = stage.getScene();

                    scene.setRoot(gameRoot);
                    scene.setCursor(Cursor.DEFAULT);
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

    @FXML
    private void changeSceneToMenu(MouseEvent e) {
        if(e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 1){
            SoundManager.clickSound.play();
            javafx.animation.FadeTransition fadeOut = new javafx.animation.FadeTransition(javafx.util.Duration.seconds(1), root);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);

            fadeOut.setOnFinished(event -> {
                try {
                    Parent gameRoot = FXMLLoader.load(getClass().getResource("MenuLayout.fxml"));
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




    private void roundEdges(ImageView imageView) {
        Rectangle clip = new Rectangle(imageView.getFitWidth(), imageView.getFitHeight());
        clip.setArcWidth(30);
        clip.setArcHeight(30);

        clip.widthProperty().bind(imageView.fitWidthProperty());
        clip.heightProperty().bind(imageView.fitHeightProperty());

        imageView.setClip(clip);
    }


}
