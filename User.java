import java.io.Serializable;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class User implements Serializable{

    private static final long serialVersionUID = 1l;

    private String username;
    private String passwordHash;

    public User (String username, String password){
        this.username = username;
        this.passwordHash = hashPassword(password);
    }

    public String getUsername(){
        return username;
    }

    public boolean checkPassword(String password){
        return passwordHash.equals(hashPassword(password));
    }

    private String hashPassword(String password){
        try{
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();

            for (byte b : hashBytes){
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        }catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 hashtag not supported.");
        }
    }

    public void resetPassword(String newPassword) {
    }
}