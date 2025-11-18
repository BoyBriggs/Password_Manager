import java.util.HashMap;

public class UserManager {

    private HashMap<String, User> users = new HashMap<>(); // remove static
    private User currentUser = null;

    // Instance method instead of static
    public boolean registerUser(String username, String password) {
        if (users.containsKey(username)) {
            System.out.println("Registration failed: username already exists.");
            return false;
        }

        users.put(username, new User(username, password));
        return true;
    }

    public boolean login(String username, String password) {
        if (currentUser != null) {
            System.out.println("Login failed: A user is already logged in (" +
                    currentUser.getUsername() + ").");
            return false;
        }

        if (!users.containsKey(username)) {
            return false;
        }

        User user = users.get(username);

        if (user.checkPassword(password)) {
            currentUser = user;
            return true;
        }

        return false;
    }

    public void logout() {
        currentUser = null;
    }

    public boolean resetPassword(String username, String newPassword) {
        if (!users.containsKey(username)) {
            return false;
        }
        users.get(username).resetPassword(newPassword);
        return true;
    }

    public User getUser(String username) {
        return users.get(username);
    }

    public User getCurrentUser() {
        return currentUser;
    }

    // Optional: method to save users to a file for persistence
    public void saveUsers() {
        // implement saving to file if you want accounts to persist after restart
    }
}
