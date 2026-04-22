package com.c0lap5o.domain;

import java.time.LocalDateTime;
import java.util.List;

public interface Session {
    String getSessionId();
    void setSessionId(String sessionId);

    String getUserId();
    void setUserId(String userId);

    String getUsername();
    void setUsername(String username);

    List<String> getRoles();
    void setRoles(List<String> roles);

    LocalDateTime getCreatedAt();
    void setCreatedAt(LocalDateTime createdAt);

    LocalDateTime getLastAccess();
    void setLastAccess(LocalDateTime lastAccess);

    int getRequestCount();
    void setRequestCount(int requestCount);

    // Metadata setters
    void setClientIp(String clientIp);
    void setUserAgent(String userAgent);
    void setDeviceType(String deviceType);
    void setDeviceName(String deviceName);
    void setAppVersion(String appVersion);
    void setClientApp(String clientApp);
    void setOsName(String osName);
    void setBrowserName(String browserName);
}
