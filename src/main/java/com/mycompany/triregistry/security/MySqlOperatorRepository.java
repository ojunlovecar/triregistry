package com.mycompany.triregistry.security;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.EnumSet;
import java.util.Set;
import javax.sql.DataSource;

/**
 * master_db.shokuin から職員情報を取得するリポジトリ。
 * 接続情報はコードに埋め込まず、JNDI DataSource から受け取る。
 */
public final class MySqlOperatorRepository implements OperatorRepository 
{
    private static final String SELECT_SQL =
            "SELECT shokuin_no, kana_name, password_hash, "
          + "ido_gyomu_flg, shomei_gyomu_flg, kessai_flg, "
          + "minkei_gyomu_flg, system_maintenance_flg "
          + "FROM master_db.shokuin WHERE shokuin_no = ?";

    private final DataSource dataSource;
    
    // 存在しないIDの照合用。固定値のため、実在アカウントのハッシュとしては使用しない。
    private static final String DUMMY_HASH ="PBKDF2WithHmacSHA256$310000$MDEyMzQ1Njc4OWFiY2RlZg$AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA";

    public MySqlOperatorRepository(DataSource dataSource) {
        if (dataSource == null) 
        {
            throw new IllegalArgumentException("DataSource が必要です");
        }
        
        this.dataSource = dataSource;
    }

    @Override
    public Operator find(String operatorId) 
    {
        if (operatorId == null || operatorId.isEmpty()) 
        {
            return null;
        }
            
        try (Connection con = dataSource.getConnection();
            PreparedStatement ps = con.prepareStatement(SELECT_SQL))
        {
            
            ps.setString(1, operatorId);
            
            try(ResultSet rs = ps.executeQuery())
            {
                if (!rs.next()) 
                {
                    return null;
                }

                return toOperator(rs);
            }

        }
        catch (SQLException ex) 
        {
            throw new IllegalStateException("職員情報の取得に失敗しました", ex);
        }
    }

    @Override
    public boolean verifyPassword(String operatorId, String password) {
        if (operatorId == null || operatorId.isEmpty() || password == null) 
        {
            return false;
        }    

        try 
        {
            Connection con = dataSource.getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT password_hash FROM master_db.shokuin WHERE shokuin_no = ?");
            ps.setString(1, operatorId);
            
            try(ResultSet rs = ps.executeQuery())
            {
                if (!rs.next()) 
                {
                    // 存在しないIDについてもPBKDF2を実行し、ID有無による時間差を抑える。
                    PasswordHash.verify(password, DUMMY_HASH);
                    return false;
                }

                String encoded = rs.getString("password_hash");

                // パスワード照合
                return PasswordHash.verify(password, encoded);
            }
        } 
        catch (SQLException ex) 
        {
            throw new IllegalStateException("パスワード照合に失敗しました", ex);
        }
    }

    private static Operator toOperator(ResultSet rs) throws SQLException 
    {
        Set<Qualification> qualifications = EnumSet.noneOf(Qualification.class);
        addIfEligible(qualifications, Qualification.IDO, rs.getString("ido_gyomu_flg"));
        addIfEligible(qualifications, Qualification.SHOMEI, rs.getString("shomei_gyomu_flg"));
        addIfEligible(qualifications, Qualification.KESSAI, rs.getString("kessai_flg"));
        addIfEligible(qualifications, Qualification.MINKEI, rs.getString("minkei_gyomu_flg"));
        addIfEligible(qualifications, Qualification.SYSTEM_MAINTENANCE,
                rs.getString("system_maintenance_flg"));
        return new Operator(rs.getString("shokuin_no"), rs.getString("kana_name"), qualifications);
    }

    /** SQL定義上、0 が「適」。NULLや想定外の値は不許可として扱う。 */
    private static void addIfEligible(Set<Qualification> target, Qualification q, String flag) 
    {
        if ("0".equals(flag)) 
        {
            target.add(q);
        }
    }

}
