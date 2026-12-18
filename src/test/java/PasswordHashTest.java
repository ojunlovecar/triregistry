/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author okjun
 */

import com.mycompany.triregistry.security.PasswordHash;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Arrays;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;

public class PasswordHashTest 
{
    // MySQL接続設定
    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/master_db?serverTimezone=Asia/Tokyo";

    // MySQL接続ユーザー名
    private static final String DB_USER = "root";

    public static void main(String[] args) {

        // 職員番号を入力
        String operatorId = JOptionPane.showInputDialog(
                null,
                "職員番号を入力してください"
        );

        if (operatorId == null || operatorId.isBlank()) {
            return;
        }

        // パスワードを入力
        JPasswordField passwordField = new JPasswordField();

        int result = JOptionPane.showConfirmDialog(
                null,
                passwordField,
                "確認用パスワードを入力してください",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        char[] passwordChars = passwordField.getPassword();
        String password = new String(passwordChars);

        Arrays.fill(passwordChars, '\0');

        // SQL
        String sql =
                "SELECT password_hash "
                + "FROM master_db.shokuin "
                + "WHERE shokuin_no = ?";

        try (Connection con = DriverManager.getConnection(
                    DB_URL,
                    DB_USER,
                    System.getenv("MYSQL_PASSWORD"));

             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, operatorId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    System.out.println("職員番号：該当なし");
                    return;
                }

                String encoded = rs.getString("password_hash");

                if (encoded == null || encoded.isBlank()) {
                    System.out.println("ハッシュ形式：未設定");
                    System.out.println("照合結果：確認不可");
                    return;
                }

                // ハッシュ形式を確認
                System.out.println(
                        "ハッシュ形式："
                        + PasswordHash.identifyFormat(encoded)
                );

                // パスワードを照合
                boolean matched =
                        PasswordHash.verify(password, encoded);

                // 照合結果を表示
                System.out.println(
                        "パスワード照合結果："
                        + (matched ? "一致" : "不一致")
                );
            }

        } catch (Exception e) {

            System.out.println("エラー：" + e.getMessage());
            e.printStackTrace();

        } finally {

            password = null;
        }
    }
}
