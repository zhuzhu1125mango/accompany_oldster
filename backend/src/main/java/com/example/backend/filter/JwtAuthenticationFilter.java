package com.example.backend.filter;

import com.example.backend.config.JwtConfig;
import com.example.backend.service.TokenBlacklistService;
import com.example.backend.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtUtil jwtUtil;
    private final JwtConfig jwtConfig;
    private final TokenBlacklistService tokenBlacklistService;

    @Autowired
    public JwtAuthenticationFilter(JwtUtil jwtUtil, JwtConfig jwtConfig, TokenBlacklistService tokenBlacklistService) {
        this.jwtUtil = jwtUtil;
        this.jwtConfig = jwtConfig;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String token = null;
        String requestPath = request.getRequestURI();

        logger.debug("Processing request: {}", requestPath);

        String authorizationHeader = request.getHeader(jwtConfig.getHeaderString());
        if (authorizationHeader != null && authorizationHeader.startsWith(jwtConfig.getTokenPrefix())) {
            token = authorizationHeader.substring(jwtConfig.getTokenPrefix().length()).trim();
            logger.debug("Token found in Authorization header");
        }

        if (token == null) {
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if ("JWT-TOKEN".equals(cookie.getName())) {
                        token = cookie.getValue();
                        logger.debug("Token found in Cookie: JWT-TOKEN");
                        break;
                    }
                }
            } else {
                logger.debug("No cookies found in request");
            }
        }

        if (token != null && !token.isEmpty()) {
            try {
                if (tokenBlacklistService.isBlacklisted(token)) {
                    logger.warn("Token is blacklisted, returning 401");
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    return;
                }

                authenticateFromToken(request, token);
            } catch (IllegalStateException e) {
                logger.warn("Token blacklist store unavailable, continuing with JWT validation only: {}", e.getMessage());
                authenticateFromToken(request, token);
            } catch (Exception e) {
                logger.warn("JWT token validation failed: {}", e.getMessage());
            }
        } else {
            logger.debug("No token found in request");
        }

        chain.doFilter(request, response);
    }

    private void authenticateFromToken(HttpServletRequest request, String token) {
        String username = jwtUtil.extractUsername(token);
        logger.debug("Extracted username from token: {}", username);

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            if (!jwtUtil.isTokenExpired(token)) {
                String role = jwtUtil.extractRole(token);
                logger.debug("Extracted role from token: {}", role);
                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        Collections.singletonList(new SimpleGrantedAuthority(role))
                );
                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                logger.debug("Authentication set for user: {}, role: {}", username, role);
            } else {
                logger.debug("Token is expired");
            }
        }
    }
}
