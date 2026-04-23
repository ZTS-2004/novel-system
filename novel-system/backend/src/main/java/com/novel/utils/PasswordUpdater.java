package com.novel.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.sql.*;

public class PasswordUpdater {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hashedPassword = encoder.encode("123456");
        System.out.println("Generated hash: " + hashedPassword);
        
        // Update admin password
        String url = "jdbc:mysql://localhost:3306/novel_system?useSSL=false&serverTimezone=Asia/Shanghai";
        String user = "root";
        String password = "123456";
        
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "UPDATE user SET password = ? WHERE username = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, hashedPassword);
                pstmt.setString(2, "管理员001");
                int rows = pstmt.executeUpdate();
                System.out.println("Updated admin password, rows affected: " + rows);
            }
            
            // Also update writer01
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, hashedPassword);
                pstmt.setString(2, "writer01");
                int rows = pstmt.executeUpdate();
                System.out.println("Updated writer01 password, rows affected: " + rows);
            }
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }
}
