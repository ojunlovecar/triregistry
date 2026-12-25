/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.koseki.search;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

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
            + "tr.relationship AS test_relationship, "
            + "tr.gender AS test_gender "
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
            PreparedStatement ps = conn.prepareStatement(sql)) 
        {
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
                            rs.getString("test_relationship"),
                            rs.getString("test_gender")
                    );

                    members.add(member);
                }
            }

        } 
        catch (SQLException e) 
        {
            throw new RuntimeException("戸籍構成員の取得に失敗しました。", e);
        }
        
        // 筆頭者の配偶者区分を取得
        String headHaigushaKbn = null;

        for (KosekiMember member : members)
        {
            if ("1".equals(member.getHittoshaKbn()))
            {
                headHaigushaKbn = member.getHaigushaKbn();
                break;
            }
        }

        // 筆頭者の配偶者に該当する構成員を判定
        String targetHaigushaKbn = null;

        if ("1".equals(headHaigushaKbn))
        {
            // 筆頭者が夫の場合、妻を配偶者として表示
            targetHaigushaKbn = "2";
        }
        else if ("2".equals(headHaigushaKbn))
        {
            // 筆頭者が妻の場合、夫を配偶者として表示
            targetHaigushaKbn = "1";
        }

        if (targetHaigushaKbn != null)
        {
            for (KosekiMember member : members)
            {
                if (!"1".equals(member.getHittoshaKbn())
                        && targetHaigushaKbn.equals(member.getHaigushaKbn()))
                {
                    member.setHaigushaDisplay(true);
                }
            }
        }
        
        // 「子」に該当する構成員を抽出
        List<KosekiMember> children = new ArrayList<>();

        for (KosekiMember member : members)
        {
            if ("子".equals(member.getTestRelationship())            
            && member.getBirthDate() != null
            && member.getBirthDate().matches("\\d{8}"))
            {
                children.add(member);
            }
        }

        // 生年月日順、同じ場合は個人番号順
        children.sort(
            Comparator.comparing(
                KosekiMember::getBirthDate,
                Comparator.nullsLast(String::compareTo)
            ).thenComparing(
                KosekiMember::getKojinNo,
                Comparator.nullsLast(String::compareTo)
            )
        );

        // 男女別に出生順位を集計
        Map<String, Integer> birthOrder = new HashMap<>();
        
        //男性側の続柄
        String[] maleLabels = {"長男", "二男", "三男", "四男", "五男"};
        
        //女性側の続柄
        String[] femaleLabels = {"長女", "二女", "三女", "四女", "五女"};

        for (KosekiMember child : children)
        {
            String gender = child.getTestGender();

            if (!"男".equals(gender) && !"女".equals(gender))
            {
                continue;
            }

            int order = birthOrder.getOrDefault(gender, 0) + 1;
            birthOrder.put(gender, order);

            String[] labels = "男".equals(gender)
                    ? maleLabels
                    : femaleLabels;

            if (order <= labels.length)
            {
                child.setFuboZokugaraDisplay(labels[order - 1]);
            }
        }
        
        return members;
    }
}
