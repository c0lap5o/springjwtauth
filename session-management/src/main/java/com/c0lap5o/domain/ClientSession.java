package com.c0lap5o.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientSession implements Session {
    private String sessionId;
    private String userId;
    private String username;
    private List<String> roles;

    //Client metadata
    private String clientIp;
    private String userAgent;
    private String deviceType;      // "mobile", "desktop", "tablet"
    private String deviceName;      // "iPhone 14", "Chrome Windows"
    private String appVersion;      // "1.2.3"
    private String clientApp;       // "web", "android", "ios"
    private String osName;          // "iOS 17", "Windows 11"
    private String browserName;     // "Chrome", "Safari"

    //Audit
    private LocalDateTime createdAt;
    private LocalDateTime lastAccess;
    private int requestCount;


}
