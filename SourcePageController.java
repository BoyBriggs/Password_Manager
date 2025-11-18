import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class SourcePageController {
    private Stage stage;
    private Scene scene;
    private Parent root;

    public void updatePasswordPressed(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("UpdatePassword.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
    public void deletePasswordPressed(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("DeletePassword.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
}
