// Uses swing for ui 

// package viewfile;

// import javax.swing.*;
// import java.nio.file.*;
// import org.json.JSONArray;
// import org.json.JSONObject;
// import java.util.ArrayList;

// public class Main{
//     private static ArrayList<Entry> entries = new ArrayList<>();

//     public static void main(String[] args) {
//         SwingUtilities.invokeLater(() -> {
//             // Load JSON from hard-coded path
//             if (!loadJSON()) {
//                 JOptionPane.showMessageDialog(null, "Failed to load JSON. Exiting.");
//                 System.exit(0);
//             }

//             // Create UI
//             JFrame frame = new JFrame("Password Viewer");
//             frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//             frame.setSize(400, 300);

//             DefaultListModel<String> listModel = new DefaultListModel<>();
//             for (Entry e : entries) {
//                 listModel.addElement(e.getWebsite() + " : " + e.getPassword());
//             }

//             JList<String> list = new JList<>(listModel);
//             JScrollPane scrollPane = new JScrollPane(list);

//             frame.add(scrollPane);
//             frame.setVisible(true);
//         });
//     }

//     private static boolean loadJSON() {
//     try {
//         // Print current working directory
//         System.out.println("Current directory: " + System.getProperty("user.dir"));
        
//         Path jsonPath = Paths.get("viewfile/passwords.json");
//         System.out.println("Looking for file at: " + jsonPath.toAbsolutePath());
        
//         // Check if file exists
//         if (!Files.exists(jsonPath)) {
//             System.err.println("File does not exist at: " + jsonPath.toAbsolutePath());
//             return false;
//         }

//         String content = new String(Files.readAllBytes(jsonPath));
//         System.out.println("JSON content loaded: " + content);

//         JSONArray arr = new JSONArray(content);
//         for (int i = 0; i < arr.length(); i++) {
//             JSONObject obj = arr.getJSONObject(i);
//             Entry entry = new Entry();
//             entry.setWebsite(obj.getString("website"));
//             entry.setPassword(obj.getString("password"));
//             entries.add(entry);
//         }

//         System.out.println("Successfully loaded " + entries.size() + " entries");
//         return true;
//     } catch (Exception e) {
//         System.err.println("Error loading JSON:");
//         e.printStackTrace();
//         return false;
//     }
// }
// }