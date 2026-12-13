package com.mycompany.triregistry.security;

/**
 * 操作者情報の取得とパスワード照合。
 * 仕様書(機能・帳票要件 10.3.1)は、認証を標準準拠システム内で実装するか認証基盤等で実装するかを問わないとしているため、
 * 本番では DB や認証基盤に接続する実装へ差し替える。
 */
public interface OperatorRepository {

    /** 操作者を返す。存在しなければ null。 */
    Operator find(String operatorId);

    /** パスワードが正しければ true。存在しないIDでも、処理時間で有無が分からないよう同等の処理を行うこと。 */
    boolean verifyPassword(String operatorId, String password);
}
