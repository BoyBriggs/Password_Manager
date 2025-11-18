import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class UpdatePasswordController {
    private Stage stage;
    private Scene scene;
    private Parent root;



    @FXML
    private Button updateButton;
    @FXML
    private TextField inputPassword;
    @FXML
    private Label instructionLabel;
    @FXML
    private Label choiceLabel;
    @FXML
    private Label orLabel;
    @FXML
    private Button generateButton;
    @FXML
    private ChoiceBox dropDown;
    @FXML
    private Label successLabel;

    public void generatePasswordPressed(ActionEvent event) throws IOException {
        inputPassword.setText(PasswordGenerator.generate(12,true, true, true,  true));
        //how should the user give parameter input? A set default for this?
    }

    String password;

    public void updateButtonPressed(ActionEvent event) throws IOException {
        password = inputPassword.getText();
        //if password is input and valid (what are parameters?, update and print successful
        if (password.length() > 1){
            //update the system, how exactly? Where?
            successLabel.setVisible(true);
            orLabel.setVisible(false);
            updateButton.setVisible(false);
            inputPassword.setVisible(false);
            choiceLabel.setVisible(false);
            generateButton.setVisible(false);
            dropDown.setVisible(false);
            instructionLabel.setVisible(false);

        }
//        else-if(password.){
//
//        }

        //else print update unsuccessful
        else{
            instructionLabel.setVisible(true);
        }


        System.out.println(password);

    }


    //choose what password to change (based on application??)
    // probs a dropdown option if possible? where to pull from

    // type new password here OR


    //generate a password button using generate feature?

    //return to homepage option? for all pages
}
