package com.mycompany.triregistry;

import java.time.Clock;
import java.time.Duration;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import com.mycompany.triregistry.security.LoginService;
import com.mycompany.triregistry.security.MySqlOperatorRepository;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/** アプリ起動時に LoginService を ServletContext へ登録する。 */
@WebListener
public class AppInitializer implements ServletContextListener {

    public static final String LOGIN_SERVICE = "loginService";
    public static final String DATA_SOURCE = "dataSource";

    @Override
    public void contextInitialized(ServletContextEvent sce) 
    {
        ServletContext ctx = sce.getServletContext();
        int maxFailures = intParam(ctx, "koseki.login.maxFailures", 5);
        int lockMinutes = intParam(ctx, "koseki.login.lockMinutes", 30);

        try 
        {
            String jndiName = ctx.getInitParameter("koseki.datasource.jndi");
            if (jndiName == null || jndiName.trim().isEmpty()) 
            {
                jndiName = "java:comp/env/jdbc/MasterDb";
            }
            DataSource dataSource = (DataSource) new InitialContext().lookup(jndiName);
            ctx.setAttribute(DATA_SOURCE, dataSource);

            LoginService service = new LoginService(new MySqlOperatorRepository(dataSource),maxFailures, Duration.ofMinutes(lockMinutes), Clock.systemUTC());
            ctx.setAttribute(LOGIN_SERVICE, service);
        }
        catch (NamingException ex) 
        {
            throw new IllegalStateException("MySQL DataSource を取得できません。JNDI設定を確認してください。", ex);
        }
    }

    private static int intParam(ServletContext ctx, String name, int defaultValue) 
    {
        String value = ctx.getInitParameter(name);
        if (value == null || value.trim().isEmpty()) 
        {
            return defaultValue;
        }    
            
        try {
            int parsed = Integer.parseInt(value.trim());
            if (parsed < 1) 
            {
                throw new NumberFormatException("1未満");
            }
                
            return parsed;
        } 
        catch (NumberFormatException ex) 
        {
            throw new IllegalArgumentException(name + " は1以上の整数で指定してください: " + value);
        }
    }

}
