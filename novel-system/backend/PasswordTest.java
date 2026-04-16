import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hashedPassword = "$2a$10$mWErBAkzHBqYK2Q3iXzZmu4xOl3M3dmEy2G4PJsHMDP2MpC5/aF.2";
        
        System.out.println("Testing password '123456':");
        boolean matches = encoder.matches("123456", hashedPassword);
        System.out.println("Result: " + matches);
        
        if (!matches) {
            System.out.println("\nGenerating new hash for '123456':");
            String newHash = encoder.encode("123456");
            System.out.println("New hash: " + newHash);
            
            System.out.println("\nVerifying new hash:");
            boolean verifyNew = encoder.matches("123456", newHash);
            System.out.println("Result: " + verifyNew);
        }
    }
}
