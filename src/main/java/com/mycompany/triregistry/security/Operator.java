package com.mycompany.triregistry.security;

import java.io.Serializable;

/** ログイン中の操作者(職員)。パスワードは保持しない。セッションに格納される。 */
public final class Operator implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private final String name;
    private final Qualification qualification;

    public Operator(String id, String name, Qualification qualification) {
        this.id = id;
        this.name = name;
        this.qualification = qualification;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Qualification getQualification() {
        return qualification;
    }

    public String getQualificationLabel() {
        return qualification.getLabel();
    }
}
