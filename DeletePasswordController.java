import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class DeletePasswordController {
    private Stage stage;
    private Scene scene;
    private Parent root;

    @FXML
    private ChoiceBox dropDown;
    @FXML
    private Label choiceLabel;
    @FXML
    private Button deleteButton;
    @FXML
    private Label successLabel;

    public void deletePressed(ActionEvent event) throws IOException {
        //delete from system
        //how are passwords choosen to delete? might be completly different idk
        //if an option is choosen then:
        dropDown.setVisible(false);
        deleteButton.setVisible(false);
        choiceLabel.setVisible(false);
        successLabel.setVisible(true);


    }
    //back to homepage option?
}


