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
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.*;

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

                // UTF-8方式で照合
                boolean resultA = testSalt(password, encoded, false);

                // Base64デコード方式で照合
                boolean resultB = testSalt(password, encoded, true);

                // 結果表示
                System.out.println("UTF-8方式：" + resultA);
                System.out.println("Base64方式：" + resultB);
                
                // PasswordHash.java本体の照合処理
                boolean actualResult =
                        PasswordHash.verify(password, encoded);

                System.out.println("PasswordHash.verify()：" + (actualResult ? "一致" : "不一致"));
                System.out.println("file.encoding = " + System.getProperty("file.encoding"));
                System.out.println("defaultCharset = " + Charset.defaultCharset());
                System.out.println("日本語テスト：ログイン成功");
            }

        } catch (Exception e) {

            System.out.println("エラー：" + e.getMessage());
            e.printStackTrace();

        } finally {

            password = null;
        }
    }
    
    // saltの形式を変えてPBKDF2を検証する
    private static boolean testSalt(String password,String encoded,boolean decodeBase64) 
    {
        try {
            String[] parts = encoded.split("\\$", -1);

            int iterations = Integer.parseInt(parts[1]);

            byte[] salt;

            if (decodeBase64) {
                // Base64デコード方式
                salt = Base64.getDecoder().decode(parts[2]);
            } else {
                // UTF-8変換方式
                salt = parts[2].getBytes(StandardCharsets.UTF_8);
            }

            byte[] expected =
                    Base64.getDecoder().decode(parts[3]);

            PBEKeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    iterations,
                    256
            );

            try {
                SecretKeyFactory factory =
                        SecretKeyFactory.getInstance(
                                "PBKDF2WithHmacSHA256"
                        );

                byte[] actual =
                        factory.generateSecret(spec).getEncoded();

                return MessageDigest.isEqual(expected, actual);

            } finally {
                spec.clearPassword();
            }

        } catch (Exception ex) {
            return false;
        }
    }
}
