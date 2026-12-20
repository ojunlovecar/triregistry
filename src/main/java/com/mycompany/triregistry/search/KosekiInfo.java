/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.triregistry.search;

/**
 * 戸籍情報を保持
 * @author okjun
 */
public class KosekiInfo 
{
    private String kosekiNo;
    private String henseiDate;
    private String shojoDate;
    private Integer kirokuCount;
    private Integer zaisekiCount;
    private String honseki;
    private String hittoshaName;

    public KosekiInfo(
            String kosekiNo,
            String henseiDate,
            String shojoDate,
            Integer kirokuCount,
            Integer zaisekiCount,
            String honseki,
            String hittoshaName) {

        this.kosekiNo = kosekiNo;
        this.henseiDate = henseiDate;
        this.shojoDate = shojoDate;
        this.kirokuCount = kirokuCount;
        this.zaisekiCount = zaisekiCount;
        this.honseki = honseki;
        this.hittoshaName = hittoshaName;
    }

    public String getKosekiNo() {
        return kosekiNo;
    }

    public String getHenseiDate() {
        return henseiDate;
    }

    public String getShojoDate() {
        return shojoDate;
    }

    public Integer getKirokuCount() {
        return kirokuCount;
    }

    public Integer getZaisekiCount() {
        return zaisekiCount;
    }

    public String getHonseki() {
        return honseki;
    }

    public String getHittoshaName() {
        return hittoshaName;
    }
}
