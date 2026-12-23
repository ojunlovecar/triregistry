/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.triregistry.search;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

/**
 *
 * @author okjun
 */
public class MySqlKosekiMemberRepository implements KosekiMemberRepository
{
        private final DataSource dataSource;

    public MySqlKosekiMemberRepository(DataSource dataSource) 
    {
        this.dataSource = dataSource;
    }

    @Override
    public List<KosekiMember> findByKosekiNo(String kosekiNo) 
    {
        List<KosekiMember> members = new ArrayList<>();

        String sql =
            "SELECT "
            + "kt.kojin_no, "
            + "kt.koseki_kiroku_jun_no, "
            + "sh.kanji_name, "
            + "sh.furigana, "
            + "kt.birth_date, "
            + "kt.joseki_date, "
            + "kt.fubo_zokugara_code, "
            + "kt.yo_fubo_zokugara_code, "
            + "kt.hittosha_kbn, "
            + "kt.haigusha_kbn, "
            + "tr.relationship AS test_relationship "
            + "FROM koseki_db.kojin_tokutei kt "
            + "LEFT JOIN koseki_db.kojin_shimei sh "
            + "ON sh.kojin_no = kt.kojin_no "
            + "AND sh.rireki_no = ( "
            + "    SELECT MAX(sh2.rireki_no) "
            + "    FROM koseki_db.kojin_shimei sh2 "
            + "    WHERE sh2.kojin_no = kt.kojin_no "
            + ") "
            + "LEFT JOIN koseki_db.kojin_test_relationship tr "
            + "ON tr.kojin_no = kt.kojin_no "
            + "WHERE kt.koseki_no = ? "
            + "ORDER BY "
            + "CASE "
            + "WHEN kt.hittosha_kbn = '1' THEN 1 "
            + "WHEN kt.haigusha_kbn = '1' THEN 2 "
            + "ELSE 3 "
            + "END ASC, "
            + "CASE "
            + "WHEN kt.hittosha_kbn = '1' OR kt.haigusha_kbn = '1' THEN '' "
            + "ELSE kt.birth_date "
            + "END ASC, "
            + "kt.koseki_kiroku_jun_no ASC";

        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kosekiNo);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    int junNo = rs.getInt("koseki_kiroku_jun_no");
                    Integer kosekiKirokuJunNo = rs.wasNull() ? null : junNo;

                    KosekiMember member = new KosekiMember(
                            rs.getString("kojin_no"),
                            kosekiKirokuJunNo,
                            rs.getString("kanji_name"),
                            rs.getString("furigana"),
                            rs.getString("birth_date"),
                            rs.getString("joseki_date"),
                            rs.getString("fubo_zokugara_code"),
                            rs.getString("yo_fubo_zokugara_code"),
                            rs.getString("hittosha_kbn"),
                            rs.getString("haigusha_kbn"),
                            rs.getString("test_relationship")
                    );

                    members.add(member);
                }
            }

        } 
        catch (SQLException e) 
        {
            throw new RuntimeException("戸籍構成員の取得に失敗しました。", e);
        }

        return members;
    }
}
