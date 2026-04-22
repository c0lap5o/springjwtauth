package com.c0lap5o.useragent;

import com.c0lap5o.domain.ClientSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserAgentConfigUtilsTest {

    @Mock
    private HttpSession httpSession;

    @Mock
    private HttpServletRequest request;

    private UserAgentConfig userAgentConfig;
    private UserAgentConfigUtils userAgentConfigUtils;

    @BeforeEach
    void setUp() {
        userAgentConfig = new UserAgentConfig();
        
        Map<String, String> browsers = new HashMap<>();
        browsers.put("chrome", "chrome/");
        browsers.put("firefox", "firefox/");
        userAgentConfig.setBrowsers(browsers);

        Map<String, String> devices = new HashMap<>();
        devices.put("mobile", "mobile,android,iphone");
        devices.put("desktop", "windows,mac,linux");
        userAgentConfig.setDevices(devices);

        Map<String, String> os = new HashMap<>();
        os.put("windows", "windows");
        os.put("android", "android");
        userAgentConfig.setOs(os);

        userAgentConfigUtils = new UserAgentConfigUtils(userAgentConfig, httpSession);
    }

    @Test
    void shouldPopulateBasicMetadataWithChromeOnWindows() {
        ClientSession session = new ClientSession();
        String ua = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
        
        when(request.getHeader("User-Agent")).thenReturn(ua);
        when(request.getRemoteAddr()).thenReturn("192.168.1.1");

        userAgentConfigUtils.populateBasicMetadata(session, request);

        assertEquals(ua, session.getUserAgent());
        assertEquals("192.168.1.1", session.getClientIp());
        assertEquals("chrome", session.getBrowserName());
        assertEquals("desktop", session.getDeviceType());
        assertEquals("windows", session.getOsName());
        assertEquals(1, session.getRequestCount());
        assertNotNull(session.getCreatedAt());
        assertNotNull(session.getLastAccess());
        
        verify(httpSession).setAttribute("sessionData", session);
    }

    @Test
    void shouldHandleXForwardedFor() {
        ClientSession session = new ClientSession();
        when(request.getHeader("X-Forwarded-For")).thenReturn("10.0.0.1, 192.168.1.1");
        when(request.getHeader("User-Agent")).thenReturn("chrome/");
        
        userAgentConfigUtils.populateBasicMetadata(session, request);
        
        assertEquals("10.0.0.1", session.getClientIp());
    }

    @Test
    void shouldIdentifyMobileAndroid() {
        ClientSession session = new ClientSession();
        String ua = "Mozilla/5.0 (Android 14; Mobile; rv:120.0) Gecko/120.0 Firefox/120.0";
        
        when(request.getHeader("User-Agent")).thenReturn(ua);
        
        userAgentConfigUtils.populateBasicMetadata(session, request);
        
        assertEquals("firefox", session.getBrowserName());
        assertEquals("mobile", session.getDeviceType());
        assertEquals("android", session.getOsName());
    }

    @Test
    void shouldReturnUnknownForUnrecognizedUA() {
        ClientSession session = new ClientSession();
        when(request.getHeader("User-Agent")).thenReturn("Unknown Browser 1.0");
        
        userAgentConfigUtils.populateBasicMetadata(session, request);
        
        assertEquals("unknown", session.getBrowserName());
        assertEquals("unknown", session.getDeviceType());
        assertEquals("unknown", session.getOsName());
    }

    @Test
    void shouldIncrementRequestCount() {
        ClientSession session = new ClientSession();
        session.setRequestCount(5);
        
        userAgentConfigUtils.populateBasicMetadata(session, request);
        
        assertEquals(6, session.getRequestCount());
    }

    @Test
    void shouldHandleNullSessionOrRequest() {
        assertNull(userAgentConfigUtils.populateBasicMetadata(null, request));
        ClientSession session = new ClientSession();
        assertEquals(session, userAgentConfigUtils.populateBasicMetadata(session, null));
    }
}
