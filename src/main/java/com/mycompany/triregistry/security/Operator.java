package com.mycompany.triregistry.security;

import java.io.Serializable;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * ログイン中の職員情報。
 * shokuin テーブルには表示用の漢字氏名がないため、name には kana_name を設定する。
 * パスワードやハッシュ値は保持しない。
 */
public final class Operator implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String name;
    private final Set<Qualification> qualifications;

    public Operator(String id, String name, Set<Qualification> qualifications) {
        this.id = id;
        this.name = name == null ? "" : name;
        EnumSet<Qualification> copy = qualifications == null || qualifications.isEmpty()
                ? EnumSet.noneOf(Qualification.class)
                : EnumSet.copyOf(qualifications);
        this.qualifications = Collections.unmodifiableSet(copy);
    }

    public String getId() {
        return id;
    }

    /** 職員テーブルの kana_name。 */
    public String getName() {
        return name;
    }

    public boolean hasQualification(Qualification qualification) {
        return qualification != null && qualifications.contains(qualification);
    }

    public Set<Qualification> getQualifications() {
        return qualifications;
    }

    public String getQualificationLabel() {
        if (qualifications.isEmpty()) {
            return "資格なし";
        }
        StringBuilder result = new StringBuilder();
        for (Qualification q : Qualification.values()) 
        {
            if (qualifications.contains(q)) 
            {
                if (result.length() > 0) 
                {
                    result.append("・");
                }
                    
                result.append(q.getLabel());
            }
        }
        return result.toString();
    }
}
