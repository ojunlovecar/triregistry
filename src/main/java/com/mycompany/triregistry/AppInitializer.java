package com.mycompany.triregistry;



import java.time.Clock;
import java.time.Duration;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import com.mycompany.triregistry.security.DemoOperatorRepository;
import com.mycompany.triregistry.security.LoginService;

/** アプリ起動時に LoginService を ServletContext へ登録する。 */
@WebListener
public class AppInitializer implements ServletContextListener {

    public static final String LOGIN_SERVICE = "loginService";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        int maxFailures = intParam(ctx, "koseki.login.maxFailures", 5);
        int lockMinutes = intParam(ctx, "koseki.login.lockMinutes", 30);

        // ★本番では DemoOperatorRepository を、自治体の認証基盤・職員DBに接続する OperatorRepository に差し替える
        LoginService service = new LoginService(
                new DemoOperatorRepository(ctx.getInitParameter("koseki.login.demoOperators")),
                maxFailures, Duration.ofMinutes(lockMinutes), Clock.systemUTC());
        ctx.setAttribute(LOGIN_SERVICE, service);
    }

    private static int intParam(ServletContext ctx, String name, int defaultValue) {
        String v = ctx.getInitParameter(name);
        if (v == null || v.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " は整数で指定してください: " + v);
        }
    }
}
