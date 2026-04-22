package com.c0lap5o.useragent;

import com.c0lap5o.domain.Session;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Map;


@Component
public class UserAgentConfigUtils {

    private final HttpSession httpSession;
    private final UserAgentConfig userAgentConfig;

    @Autowired
    public UserAgentConfigUtils(UserAgentConfig userAgentConfig, HttpSession httpSession) {
        this.userAgentConfig = userAgentConfig;
        this.httpSession = httpSession;
    }

    public <T extends Session> T populateBasicMetadata(T session, HttpServletRequest request) {
        if (session == null || request == null) {
            return session;
        }

        String uaHeader = request.getHeader("User-Agent");
        String uaLower = uaHeader != null ? uaHeader.toLowerCase() : "";

        session.setUserAgent(uaHeader);
        session.setClientIp(getClientIp(request));
        session.setBrowserName(getBrowserName(uaLower));
        session.setDeviceType(getDeviceType(uaLower));
        session.setOsName(getOsName(uaLower));

        session.setLastAccess(LocalDateTime.now());
        if (session.getCreatedAt() == null) {
            session.setCreatedAt(LocalDateTime.now());
        }

        // requestCount +1 (se tiver default 0)
        session.setRequestCount(session.getRequestCount() + 1);

        // se quiseres guardar a session no HttpSession também:
        httpSession.setAttribute("sessionData", session);

        return session;
    }

    private String getBrowserName(String uaLower) {
        return findFirstMatch(userAgentConfig.getBrowsers(), uaLower);
    }

    private String getDeviceType(String uaLower) {
        return findFirstMatch(userAgentConfig.getDevices(), uaLower);
    }

    private String getOsName(String uaLower) {
        return findFirstMatch(userAgentConfig.getOs(), uaLower);
    }

    private String findFirstMatch(Map<String, String> map, String uaLower) {
        if (uaLower == null) {
            return "unknown";
        }

        return map.entrySet().stream()
                .filter(e -> containsAny(uaLower, e.getValue()))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse("unknown");
    }

    // "chrome/,chromium" → true se UA contiver algum destes tokens
    private boolean containsAny(String uaLower, String csvKeywords) {
        if (csvKeywords == null || csvKeywords.isEmpty()) {
            return false;
        }
        return Arrays.stream(csvKeywords.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .anyMatch(uaLower::contains);
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null && !xfHeader.isEmpty()) {
            return xfHeader.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
