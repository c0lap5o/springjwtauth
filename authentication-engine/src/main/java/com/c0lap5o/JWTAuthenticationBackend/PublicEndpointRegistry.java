package com.c0lap5o.JWTAuthenticationBackend;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Discovers controller request mappings annotated as public and exposes them
 * for the security config to permit at the URL layer.
 */
@Component
public class PublicEndpointRegistry{

    /**
     * @param method may be null for ANY
     */
    public record PublicMapping(String pattern, HttpMethod method) {
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof PublicMapping other)) return false;
            return Objects.equals(pattern, other.pattern)
                    && Objects.equals(method, other.method);
        }

        @Override
        public String toString() {
            return method + " " + pattern;
        }
    }

    private final RequestMappingHandlerMapping mapping;

    // Limit scanning to controllers package (adjusted to new rest-api package)
    private static final String CONTROLLERS_BASE_PACKAGE = "com.c0lap5o.JWTAuthenticationBackend.authentication.controller";

    private final Set<PublicMapping> discovered = new LinkedHashSet<>();

    private final Logger LOG = LoggerFactory.getLogger(PublicEndpointRegistry.class);
    public PublicEndpointRegistry(Map<String, RequestMappingHandlerMapping> mappings) {
        // Prefer the standard MVC handler mapping bean name, fall back to any available
        RequestMappingHandlerMapping preferred = mappings.get("requestMappingHandlerMapping");
        if (preferred == null && !mappings.isEmpty()) {
            preferred = mappings.values().iterator().next();
        }
        this.mapping = preferred;
    }

    @PostConstruct
    public void discoverPublicEndpoints() {
        Map<RequestMappingInfo, HandlerMethod> methods = mapping.getHandlerMethods();
        methods.forEach((info, handler) -> {
            LOG.debug("Found public endpoint: {}", handler);
            Class<?> beanType = handler.getBeanType();
            // optional: restrict to controllers package
            if (!beanType.getName().startsWith(CONTROLLERS_BASE_PACKAGE)) {
                return;
            }

            boolean classPermitAll = beanType.isAnnotationPresent(PermitAll.class);
            boolean classPreAuthPermitAll = hasPreAuthorizePermitAll(beanType.getAnnotation(PreAuthorize.class));

            boolean methodPermitAll = handler.getMethod().isAnnotationPresent(PermitAll.class);
            boolean methodPreAuthPermitAll = hasPreAuthorizePermitAll(handler.getMethodAnnotation(PreAuthorize.class));

            boolean isPublic = classPermitAll || classPreAuthPermitAll || methodPermitAll || methodPreAuthPermitAll;
            if (!isPublic){
                LOG.debug("Endpoint not public {}",handler.getBeanType().getName());
                return;
            }

            // collect patterns
            Set<String> patterns = info.getPatternValues();
            // collect methods (could be empty => ANY)
            Set<HttpMethod> httpMethods = info.getMethodsCondition().getMethods()
                    .stream().map(m -> HttpMethod.valueOf(m.name())).collect(Collectors.toSet());

            if (httpMethods.isEmpty()) {
                for (String p : patterns) discovered.add(new PublicMapping(p, null));
            } else {
                for (String p : patterns) for (HttpMethod m : httpMethods) discovered.add(new PublicMapping(p, m));
            }
        });

        LOG.info("Discovered {} public endpoints", discovered.size());
        LOG.info("Public endpoints: {}", discovered);
    }

    private boolean hasPreAuthorizePermitAll(PreAuthorize pre) {
        if (pre == null) return false;
        String expr = pre.value();
        return StringUtils.hasText(expr) && expr.trim().equals("permitAll()");
    }

    public Set<PublicMapping> getPublicMappings() { return Collections.unmodifiableSet(discovered); }

    // If you still need just patterns for broad matching
    public List<String> getPublicPatterns() {
        return discovered.stream().map(pm -> pm.pattern).distinct().toList();
    }
}