/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.triregistry.search;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;

/**
 *
 * @author okjun
 */
public class MySqlKosekiInfoRepository implements KosekiInfoRepository
{
    private final DataSource dataSource;

    public MySqlKosekiInfoRepository(DataSource dataSource) 
    {
        this.dataSource = dataSource;
    }

    @Override
    public KosekiInfo findByKosekiNo(String kosekiNo) 
    {
        String sql = """
                SELECT
                    koseki_no,
                    hensei_date,
                    shojo_date,
                    kiroku_count,
                    zaiseki_count,
                    honseki,
                    hittosha_name
                FROM koseki_db.koseki_tokutei
                WHERE koseki_no = ?
                """;

        try(Connection conn = dataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql))
        {
            
            ps.setString(1, kosekiNo);
            
            try(ResultSet rs = ps.executeQuery())
            {
                if (rs.next()) 
                {
                    Number kirokuCount =(Number) rs.getObject("kiroku_count");
                    Number zaisekiCount =(Number) rs.getObject("zaiseki_count");

                    return new KosekiInfo
                    (
                            rs.getString("koseki_no"),
                            rs.getString("hensei_date"),
                            rs.getString("shojo_date"),
                            kirokuCount == null ? null : kirokuCount.intValue(),
                            zaisekiCount == null ? null : zaisekiCount.intValue(),
                            rs.getString("honseki"),
                            rs.getString("hittosha_name")
                    );
                }
            } 
        }
        catch (SQLException e) 
        {
            throw new RuntimeException("戸籍情報の取得に失敗しました。",e);
        }

        return null;
    }
}
