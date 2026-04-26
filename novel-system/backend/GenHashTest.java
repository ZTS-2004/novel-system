import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenHashTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode("admin123");
        System.out.println("Hash: " + hash);
        System.out.println("Match: " + encoder.matches("admin123", hash));
    }
}