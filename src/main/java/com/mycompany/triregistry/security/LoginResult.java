package com.mycompany.triregistry.security;

/** 認証の結果。 */
public final class LoginResult {

    public enum Status { SUCCESS, INVALID_CREDENTIALS, LOCKED }

    private final Status status;
    private final Operator operator;

    private LoginResult(Status status, Operator operator) {
        this.status = status;
        this.operator = operator;
    }

    static LoginResult success(Operator operator) {
        return new LoginResult(Status.SUCCESS, operator);
    }

    static LoginResult invalid() {
        return new LoginResult(Status.INVALID_CREDENTIALS, null);
    }

    static LoginResult locked() {
        return new LoginResult(Status.LOCKED, null);
    }

    public Status getStatus() {
        return status;
    }

    public boolean isSuccess() {
        return status == Status.SUCCESS;
    }

    /** 成功時のみ非 null。 */
    public Operator getOperator() {
        return operator;
    }
}
