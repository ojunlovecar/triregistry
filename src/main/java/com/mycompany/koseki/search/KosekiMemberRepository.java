/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.koseki.search;

import java.util.List;
/**
 *
 * @author okjun
 */
public interface KosekiMemberRepository 
{
    List<KosekiMember> findByKosekiNo(String kosekiNo);
}
