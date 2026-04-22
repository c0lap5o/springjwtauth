package com.c0lap5o.manager;

import com.c0lap5o.domain.ClientSession;
import com.c0lap5o.utils.SessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.session.Session;
import org.springframework.session.SessionRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientSessionManagerTest {

    @Mock
    private SessionRepository<Session> sessionRepository;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpSession httpSession;

    @Mock
    private Session springSession;

    @InjectMocks
    private ClientSessionManager clientSessionManager;

    @Test
    void shouldPopulateAndSaveNewSession() {
        String sessionId = "test-session-id";
        when(request.getSession()).thenReturn(httpSession);
        when(httpSession.getId()).thenReturn(sessionId);
        when(sessionRepository.findById(sessionId)).thenReturn(null);
        when(sessionRepository.createSession()).thenReturn(springSession);

        ClientSession result = clientSessionManager.populateSession(request);

        assertNotNull(result);
        assertEquals(sessionId, result.getSessionId());
        
        verify(sessionRepository).createSession();
        verify(springSession).setAttribute(eq("sessionData"), any(ClientSession.class));
        verify(sessionRepository).save(springSession);
    }

    @Test
    void shouldUpdateExistingSession() {
        String sessionId = "existing-session-id";
        when(request.getSession()).thenReturn(httpSession);
        when(httpSession.getId()).thenReturn(sessionId);
        when(sessionRepository.findById(sessionId)).thenReturn(springSession);

        ClientSession result = clientSessionManager.populateSession(request);

        assertNotNull(result);
        assertEquals(sessionId, result.getSessionId());
        
        verify(sessionRepository, never()).createSession();
        verify(springSession).setAttribute(eq("sessionData"), any(ClientSession.class));
        verify(sessionRepository).save(springSession);
    }

    @Test
    void shouldGetSessionAndIncrementRequestCount() {
        String sessionId = "session-123";
        ClientSession clientSession = new ClientSession();
        clientSession.setSessionId(sessionId);
        clientSession.setRequestCount(1);

        when(sessionRepository.findById(sessionId)).thenReturn(springSession);
        when(springSession.getAttribute("sessionData")).thenReturn(clientSession);

        ClientSession result = clientSessionManager.getSession(sessionId);

        assertNotNull(result);
        assertEquals(2, result.getRequestCount());
        verify(sessionRepository).save(springSession);
    }
}
