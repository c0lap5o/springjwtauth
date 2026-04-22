package com.c0lap5o.utils;

import com.c0lap5o.domain.ClientSession;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessionUtilsTest {

    @Mock
    private HttpServletRequest request;

    @Test
    void shouldPopulateBasicMetadata() {
        ClientSession session = new ClientSession();
        String ua = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
        
        when(request.getHeader("User-Agent")).thenReturn(ua);
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(request.getHeader("App-Version")).thenReturn("1.0.0");
        when(request.getHeader("Client-App")).thenReturn("web-app");

        SessionUtils.populateBasicMetadata(session, request);

        assertEquals(ua, session.getUserAgent());
        assertEquals("127.0.0.1", session.getClientIp());
        assertEquals("1.0.0", session.getAppVersion());
        assertEquals("web-app", session.getClientApp());
        assertEquals("desktop", session.getDeviceType());
        assertEquals("Chrome", session.getBrowserName());
        assertNotNull(session.getCreatedAt());
        assertNotNull(session.getLastAccess());
    }

    @Test
    void shouldDetectMobileSafari() {
        ClientSession session = new ClientSession();
        String ua = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1";
        
        when(request.getHeader("User-Agent")).thenReturn(ua);
        
        SessionUtils.populateBasicMetadata(session, request);
        
        assertEquals("mobile", session.getDeviceType());
        assertEquals("Safari Mobile", session.getBrowserName());
    }

    @Test
    void shouldHandleNullHeaders() {
        ClientSession session = new ClientSession();
        
        SessionUtils.populateBasicMetadata(session, request);
        
        assertNull(session.getUserAgent());
        assertNull(session.getBrowserName());
        assertNull(session.getDeviceType());
    }
}
