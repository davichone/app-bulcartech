package com.bulcartech.web.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class DeviceInterceptor implements HandlerInterceptor {

    public static final String MOBILE_APP_SESSION_ATTRIBUTE = "isMobileApp";
    public static final String MOBILE_APP_USER_AGENT_MARKER = "AppMovilCapacitor";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String userAgent = request.getHeader("User-Agent");
        boolean mobileApp = userAgent != null && userAgent.contains(MOBILE_APP_USER_AGENT_MARKER);

        // Evita crear sesiones para visitantes web sin sesión; sí crea una para la app.
        HttpSession session = request.getSession(mobileApp);
        if (session != null) {
            session.setAttribute(MOBILE_APP_SESSION_ATTRIBUTE, mobileApp);
        }

        return true;
    }
}
