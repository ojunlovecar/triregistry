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
 * 本籍地マスタへのアクセスを行うMySQL実装。
 */
public class MySqlHonsekiRepository implements HonsekiRepository
{
     private final DataSource dataSource;

    public MySqlHonsekiRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * 都道府県一覧を取得する。
     */
    @Override
    public List<Todofuken> findAllTodofuken() {

        List<Todofuken> list = new ArrayList<>();

        String sql = """
                SELECT
                    todofuken_code,
                    todofuken_name
                FROM koseki_db.todofuken_master
                ORDER BY sort_order
                """;

        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Todofuken todofuken = new Todofuken(
                        rs.getString("todofuken_code"),
                        rs.getString("todofuken_name")
                );

                list.add(todofuken);
            }

        } catch (SQLException e) {
            throw new RuntimeException("都道府県一覧の取得に失敗しました。", e);
        }

        return list;
    }

    /**
     * 都道府県コードに対応する市区町村一覧を取得する。
     */
    @Override
    public List<Shichoson> findShichosonByTodofukenCode(
            String todofukenCode) {

        List<Shichoson> list = new ArrayList<>();

        String sql = """
                SELECT
                    shichoson_code,
                    gun_name,
                    shichoson_name,
                    shichoson_kbn
                FROM koseki_db.shichoson_master
                WHERE todofuken_code = ?
                ORDER BY sort_order
                """;

        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, todofukenCode);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Shichoson shichoson = new Shichoson(
                            rs.getString("shichoson_code"),
                            rs.getString("gun_name"),
                            rs.getString("shichoson_name"),
                            rs.getString("shichoson_kbn")
                    );

                    list.add(shichoson);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("市区町村一覧の取得に失敗しました。", e);
        }

        return list;
    }

    /**
     * 市区町村コードに対応する行政区一覧を取得する。
     */
    @Override
    public List<SeireiKu> findKuByShichosonCode(
            String shichosonCode) {

        List<SeireiKu> list = new ArrayList<>();

        String sql = """
                SELECT
                    ku_code,
                    ku_name
                FROM koseki_db.seirei_ku_master
                WHERE shichoson_code = ?
                ORDER BY sort_order
                """;

        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, shichosonCode);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    SeireiKu ku = new SeireiKu(
                            rs.getString("ku_code"),
                            rs.getString("ku_name")
                    );

                    list.add(ku);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("行政区一覧の取得に失敗しました。", e);
        }

        return list;
    }
}
