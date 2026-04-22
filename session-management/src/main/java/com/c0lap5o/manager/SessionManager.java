package com.c0lap5o.manager;

import com.c0lap5o.domain.Session;
import jakarta.servlet.http.HttpServletRequest;

public interface SessionManager {
 Session getSession(String sessionId);
 Session populateSession(HttpServletRequest request);

}
