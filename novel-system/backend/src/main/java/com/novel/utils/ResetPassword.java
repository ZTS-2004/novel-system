package com.novel.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class ResetPassword {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: ResetPassword <username> <newpassword>");
            return;
        }
        String username = args[0];
        String password = args[1];

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hashedPassword = encoder.encode(password);
        System.out.println("Username: " + username);
        System.out.println("New password: " + password);
        System.out.println("Hash: " + hashedPassword);

        String url = "jdbc:mysql://localhost:3306/novel_system?useSSL=false&serverTimezone=Asia/Shanghai";
        String dbUser = "root";
        String dbPassword = "123456";

        try {
            java.sql.Connection conn = java.sql.DriverManager.getConnection(url, dbUser, dbPassword);
            String sql = "UPDATE user SET password = ? WHERE username = ?";
            java.sql.PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, hashedPassword);
            pstmt.setString(2, username);
            int rows = pstmt.executeUpdate();
            System.out.println("Rows updated: " + rows);
            pstmt.close();
            conn.close();
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
