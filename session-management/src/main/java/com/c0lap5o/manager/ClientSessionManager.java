package com.c0lap5o.manager;

import com.c0lap5o.domain.ClientSession;
import com.c0lap5o.utils.SessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.session.Session;
import org.springframework.session.SessionRepository;
import org.springframework.stereotype.Component;

@Component
public class ClientSessionManager extends AuthSessionManager<ClientSession>{

    @Autowired
    public ClientSessionManager(SessionRepository<Session> sessionRepository) {
        super(sessionRepository);
    }

    @Override
    public ClientSession populateSession(HttpServletRequest request) {
        String sessionId = request.getSession().getId();

        ClientSession session = ClientSession.builder()
                .sessionId(sessionId)
                .build();

        // Popula metadata
        SessionUtils.populateBasicMetadata(session, request);

        // Cria ou atualiza sessão
        org.springframework.session.Session springSession = sessionRepository.findById(sessionId);
        if (springSession == null) {
            springSession = sessionRepository.createSession();
        }

        saveSession(springSession, session);
        return session;
    }


}
