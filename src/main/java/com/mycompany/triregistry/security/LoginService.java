package com.mycompany.triregistry.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.Objects;

/**
 * ログイン認証。次を行う。
 * <ul>
 *   <li>操作者ID+パスワードの照合(機能・帳票要件 10.3.1)</li>
 *   <li>連続失敗によるアカウントロック(同 10.3.1「複数回の認証の失敗に対して、アカウントロック状態にできること」)</li>
 *   <li>認証ログの記録(同 10.2.2「ログイン及びログインのエラー回数等」)</li>
 * </ul>
 * ロックは一定時間で自動解除する(仕様に解除方法の定めが無いため。管理者による解除は {@link #unlock})。
 * 状態はメモリ上にあるため、サーバー再起動で消える。複数台構成にする場合は DB 等へ移すこと。
 */
public final class LoginService {

    private static final Logger AUDIT = Logger.getLogger("triregistry.audit");

    private static final class Failure 
    {
        final int count;
        final Instant lastFailure;
        final Instant lockedUntil; // null ならロックされていない

        Failure(int count, Instant lastFailure, Instant lockedUntil) 
        {
            this.count = count;
            this.lastFailure = lastFailure;
            this.lockedUntil = lockedUntil;
        }
    }

    private final OperatorRepository repository;
    private final int maxFailures;
    private final Duration lockDuration;
    private final Clock clock;
    private final ConcurrentMap<String, Failure> failures = new ConcurrentHashMap<>();

    public LoginService(OperatorRepository repository, int maxFailures, Duration lockDuration, Clock clock) 
    {
        if (maxFailures < 1) 
        {
            throw new IllegalArgumentException("maxFailures は 1 以上");
        }
        
        this.repository = Objects.requireNonNull(repository, "repository は必須です");
        this.lockDuration = Objects.requireNonNull(lockDuration, "lockDuration は必須です");
        this.clock = Objects.requireNonNull(clock, "clock は必須です");

        if (lockDuration.isZero() || lockDuration.isNegative()) 
        {
            throw new IllegalArgumentException("lockDuration は正の時間である必要があります");
        }

        this.maxFailures = maxFailures;
    }

    /** 認証する。画面側で形式チェック済みの値を渡すこと。 */
    public LoginResult authenticate(String operatorId, String password, String remoteAddr) 
    {
        Instant now = clock.instant();
        Operator operator = repository.find(operatorId);

        if (operator != null && isLocked(operatorId, now)) 
        {
            audit("LOGIN_LOCKED", operatorId, remoteAddr, null);
            return LoginResult.locked(); // ロック中は照合自体を行わない(総当たり防止)
        }

        // パスワード照合
        boolean passwordOk = repository.verifyPassword(operatorId, password);

        if (operator != null && passwordOk) 
        {
            failures.remove(operatorId);
            audit("LOGIN_SUCCESS", operatorId, remoteAddr, null);
            return LoginResult.success(operator);
        }

        if (operator != null) 
        {
            Failure f = registerFailure(operatorId, now);
            audit(f.lockedUntil != null ? "LOGIN_FAILURE_LOCKED" : "LOGIN_FAILURE", operatorId, remoteAddr,
                    "failures=" + f.count);
        } 
        else 
        {
            audit("LOGIN_FAILURE_UNKNOWN_ID", operatorId, remoteAddr, null);
        }
        
        return LoginResult.invalid();
    }

    /** 管理者によるロック解除(将来の管理画面用)。 */
    public void unlock(String operatorId) 
    {
        failures.remove(operatorId);
    }

    private boolean isLocked(String operatorId, Instant now) 
    {
        Failure f = failures.get(operatorId);
        return f != null && f.lockedUntil != null && now.isBefore(f.lockedUntil);
    }

    private Failure registerFailure(String operatorId, Instant now) 
    {
        return failures.compute(operatorId, (id, f) -> 
        {
            // ロック期間が過ぎた、または最後の失敗から十分時間が経っていれば数え直す
            boolean stale = f != null&& ((f.lockedUntil != null && !now.isBefore(f.lockedUntil))|| !now.isBefore(f.lastFailure.plus(lockDuration)));
            int count = (f == null || stale) ? 1 : f.count + 1;
            Instant lockedUntil = count >= maxFailures ? now.plus(lockDuration) : null;
            return new Failure(count, now, lockedUntil);
        });
    }

    /** ログに書く前に形式を確認し、改行などを含む値がログに混入しないようにする。 */
    private static void audit(String event, String operatorId, String remoteAddr, String detail) 
    {
        String id = OperatorIdPolicy.isValid(operatorId) ? operatorId : "(invalid)";
        String addr = remoteAddr != null && remoteAddr.matches("[0-9A-Fa-f:.]{1,45}") ? remoteAddr : "(unknown)";
        AUDIT.log(Level.INFO, "{0} operator={1} addr={2}{3}",new Object[] {event, id, addr, detail == null ? "" : " " + detail});
    }
}
