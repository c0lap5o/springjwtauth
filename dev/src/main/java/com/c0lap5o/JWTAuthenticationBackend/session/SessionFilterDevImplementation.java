package com.c0lap5o.JWTAuthenticationBackend.session;

import com.c0lap5o.JWTAuthenticationBackend.model.UserDetailsImpl;
import com.c0lap5o.domain.ClientSession;
import com.c0lap5o.manager.ClientSessionManager;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class SessionFilterDevImplementation extends OncePerRequestFilter {
    private final ClientSessionManager sessionManager;

    @Autowired
    public SessionFilterDevImplementation(ClientSessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    /**
     * Same contract as for {@code doFilter}, but guaranteed to be
     * just invoked once per request within a single request thread.
     * See {@link #shouldNotFilterAsyncDispatch()} for details.
     * <p>Provides HttpServletRequest and HttpServletResponse arguments instead of the
     * default ServletRequest and ServletResponse ones.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // Populate or update session metadata for this request
        ClientSession clientSession = sessionManager.populateSession(request);

        // If the user is authenticated, enrich the session with auth info
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof UserDetailsImpl userDetails) {
            if (userDetails.getId() != null) {
                clientSession.setUserId(String.valueOf(userDetails.getId()));
            }
            clientSession.setUsername(userDetails.getUsername());
            if (userDetails.getAuthorities() != null) {
                List<String> roles = userDetails.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList();
                clientSession.setRoles(roles);
            }
        }

        // Continue filter chain
        filterChain.doFilter(request, response);
    }
}
