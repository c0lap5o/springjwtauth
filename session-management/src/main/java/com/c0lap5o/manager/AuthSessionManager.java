package com.c0lap5o.manager;

import com.c0lap5o.domain.Session;
import com.c0lap5o.utils.SessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.session.SessionRepository;
import org.springframework.stereotype.Service;

@Service
public abstract class AuthSessionManager<T extends Session> implements SessionManager {

    protected final SessionRepository<org.springframework.session.Session> sessionRepository;

    @Autowired
    @SuppressWarnings("unchecked")
    public AuthSessionManager(SessionRepository<?> sessionRepository) {
        this.sessionRepository = (SessionRepository<org.springframework.session.Session>) sessionRepository;
    }

    public T getSession(String sessionId) {
        if (sessionRepository == null) {
            throw new IllegalStateException("No SessionRepository found");
        }

        org.springframework.session.Session springSession = sessionRepository.findById(sessionId);
        if (springSession == null) {
            return null;
        }

        @SuppressWarnings("unchecked")
        T sessionData = (T) springSession.getAttribute("sessionData");
        if (sessionData != null) {
            SessionUtils.updateAccess(sessionData);
            springSession.setAttribute("sessionData", sessionData);
            sessionRepository.save(springSession);
        }
        return sessionData;
    }

    public abstract T populateSession(HttpServletRequest request);

    protected void saveSession(org.springframework.session.Session springSession, T sessionData) {
        springSession.setAttribute("sessionData", sessionData);
        sessionRepository.save(springSession);
    }
}
