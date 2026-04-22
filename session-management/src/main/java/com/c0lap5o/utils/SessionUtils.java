package com.c0lap5o.utils;

import com.c0lap5o.domain.Session;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDateTime;

public class SessionUtils {

    public static <T extends Session> T populateBasicMetadata(T session, HttpServletRequest request) {
        if (session == null || request == null) return session;

        String userAgent = request.getHeader("User-Agent");
        String appVersion = request.getHeader("App-Version");
        String clientApp = request.getHeader("Client-App");

        session.setUserAgent(userAgent);
        session.setClientIp(getClientIp(request));
        session.setAppVersion(appVersion);
        session.setClientApp(clientApp);
        updateAccess(session);

        if (session.getCreatedAt() == null) {
            session.setCreatedAt(LocalDateTime.now());
        }

        // Device detection
        if (userAgent != null) {
            session.setDeviceType(detectDeviceType(userAgent));
            session.setBrowserName(parseBrowser(userAgent));
        }

        return session;
    }

    public static void updateAccess(Session session) {
        if (session != null) {
            session.setLastAccess(LocalDateTime.now());
            session.setRequestCount(session.getRequestCount() + 1);
        }
    }

    private static String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null && xfHeader.length() > 0) {
            return xfHeader.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private static String detectDeviceType(String userAgent) {
        String ua = userAgent.toLowerCase();
        if (ua.contains("mobile") || ua.contains("android") || ua.contains("iphone"))
            return "mobile";
        if (ua.contains("tablet") || ua.contains("ipad"))
            return "tablet";
        return "desktop";
    }

    private static String parseBrowser(String userAgent) {
        if (userAgent == null) return "Unknown";

        String ua = userAgent.toLowerCase();

        // Mobile browsers (check these before generic Safari/Chrome)
        if (ua.contains("android") && ua.contains("chrome")) return "Chrome Mobile";
        if (ua.contains("iphone") || ua.contains("ipad")) return "Safari Mobile";

        // Browsers populares (ordem importa - mais específicos primeiro)
        if (ua.contains("edg/")) return "Edge";
        if (ua.contains("chrome/") && !ua.contains("chromium")) return "Chrome";
        if (ua.contains("firefox/")) return "Firefox";
        if (ua.contains("safari/") && !ua.contains("chrome")) return "Safari";

        // Fallbacks
        if (ua.contains("webkit")) return "WebKit";
        if (ua.contains("blink")) return "Blink";
        if (ua.contains("gecko")) return "Gecko";

        return "Unknown";
    }

}

