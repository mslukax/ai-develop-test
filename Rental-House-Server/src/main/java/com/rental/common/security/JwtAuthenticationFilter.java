package com.rental.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rental.common.api.Result;
import com.rental.common.api.ResultCode;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final AntPathMatcher MATCHER = new AntPathMatcher();

    private static final String[] WHITELIST = {
            "/auth/login", "/auth/register",
            "/swagger-ui/**", "/v3/api-docs/**",
            "/upload/**"
    };

    private final JwtUtils jwtUtils;

    public JwtAuthenticationFilter(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws java.io.IOException, jakarta.servlet.ServletException {

        // requestURI includes the context-path prefix, so match against servletPath.
        String path = request.getServletPath();
        for (String pattern : WHITELIST) {
            if (MATCHER.match(pattern, path)) {
                chain.doFilter(request, response);
                return;
            }
        }

        // CORS preflight requests carry no token and are handled by WebMvcConfig.
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        String token = extractToken(request);
        if (!StringUtils.hasText(token)) {
            writeUnauthorized(response, ResultCode.UNAUTHORIZED);
            return;
        }
        if (!jwtUtils.isValid(token)) {
            writeUnauthorized(response, ResultCode.TOKEN_INVALID);
            return;
        }

        Claims claims = jwtUtils.parse(token);
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(Long.valueOf(claims.getSubject()));
        loginUser.setUsername(claims.get("username", String.class));
        Object perms = claims.get("perms");
        if (perms instanceof List<?>) {
            @SuppressWarnings("unchecked")
            List<String> list = (List<String>) perms;
            loginUser.setPermissions(list);
        }
        try {
            SecurityContext.set(loginUser);
            chain.doFilter(request, response);
        } finally {
            SecurityContext.clear();
        }
    }

    private String extractToken(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (StringUtils.hasText(auth) && auth.startsWith("Bearer ")) {
            return auth.substring(7);
        }
        return null;
    }

    private void writeUnauthorized(HttpServletResponse response, ResultCode code) throws java.io.IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JSON.writeValueAsString(Result.fail(code)));
    }
}
