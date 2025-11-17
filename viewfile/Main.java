import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import java.nio.file.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;

public class Main extends Application {
    private static ArrayList<Entry> entries = new ArrayList<>();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        // Load JSON
        if (!loadJSON()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Failed to load JSON file!");
            alert.showAndWait();
            System.exit(0);
        }

        // Create ListView
        ListView<String> listView = new ListView<>();
        for (Entry e : entries) {
            listView.getItems().add(e.getWebsite() + " : " + e.getPassword());
        }

        // Create layout
        BorderPane root = new BorderPane();
        root.setCenter(listView);

        // Create scene
        Scene scene = new Scene(root, 400, 300);
        
        // Setup stage
        primaryStage.setTitle("Password Viewer");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private static boolean loadJSON() {
        try {
            System.out.println("Current directory: " + System.getProperty("user.dir"));
            
            Path jsonPath = Paths.get("viewfile", "passwords.json");
            System.out.println("Looking for file at: " + jsonPath.toAbsolutePath());
            
            if (!Files.exists(jsonPath)) {
                System.err.println("File does not exist at: " + jsonPath.toAbsolutePath());
                return false;
            }

            String content = new String(Files.readAllBytes(jsonPath));
            System.out.println("JSON content loaded successfully!");

            JSONArray arr = new JSONArray(content);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                Entry entry = new Entry();
                entry.setWebsite(obj.getString("website"));
                entry.setPassword(obj.getString("password"));
                entries.add(entry);
            }

            System.out.println("Successfully loaded " + entries.size() + " entries");
            return true;
        } catch (Exception e) {
            System.err.println("Error loading JSON:");
            e.printStackTrace();
            return false;
        }
    }
}