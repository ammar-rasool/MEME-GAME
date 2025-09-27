import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.net.URL;
import java.util.Objects;
import java.util.ResourceBundle;

public class MenuController implements Initializable {
        @FXML
        private StackPane root;

        @FXML
        private ImageView backgroundImage;

        @FXML
        private Label playButton;

//        @FXML
//        private Label leaderboard;

        @FXML
        private Label exit;
        private Stage stage;


        @Override
        public void initialize(URL location, ResourceBundle resources) {
            backgroundImage.fitWidthProperty().bind(root.widthProperty());
            backgroundImage.fitHeightProperty().bind(root.heightProperty());
            setupInteractiveLabel(playButton);
//            setupInteractiveLabel(leaderboard);
            setupInteractiveLabel(exit);

            exit.setOnMouseClicked(e -> {
                if(e.getButton() == MouseButton.PRIMARY){
                    SoundManager.clickSound.play();
                    System.exit(0);
                }
            });

        }



    private void setupInteractiveLabel(Label label) {
        if(label == exit){
            label.setOnMouseEntered(e -> {
                scaleLabel(label, 1.1);
                SoundManager.playExitHoverSound();
            });
            label.setOnMouseExited(e -> scaleLabel(label, 1.0));
            label.setOnMousePressed(e -> scaleLabel(label, 0.95));
            label.setOnMouseReleased(e -> scaleLabel(label, 1.1));
        }else{
            label.setOnMouseEntered(e -> scaleLabel(label, 1.1));
            label.setOnMouseExited(e -> scaleLabel(label, 1.0));
            label.setOnMousePressed(e -> scaleLabel(label, 0.95));
            label.setOnMouseReleased(e -> scaleLabel(label, 1.1));
            label.setStyle("-fx-cursor: hand;");
        }

    }

    private void scaleLabel(Label label, double scale) {
        label.setScaleX(scale);
        label.setScaleY(scale);
    }
    @FXML
    private void changeSceneToStageSelection(MouseEvent e) throws Exception {
        SoundManager.playEnterGameButtonSound();
        if(e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 1){
            javafx.animation.FadeTransition fadeOut = new javafx.animation.FadeTransition(javafx.util.Duration.seconds(1), root);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);

            fadeOut.setOnFinished(event -> {
                try {
                    Parent gameRoot = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("StageSelection.fxml")));
                    if(((Node) e.getSource()).getScene().getWindow() != null){
                        stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
                    }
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


