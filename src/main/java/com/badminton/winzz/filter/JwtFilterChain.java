package com.badminton.winzz.filter;

import com.badminton.winzz.models.Users;
import com.badminton.winzz.service.CustomUserDetailsService;
import com.badminton.winzz.util.JWTutil;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;


@Component
public class JwtFilterChain extends OncePerRequestFilter {



    private static final String BEARER_PREFIX = "Bearer ";
    @Autowired
    private JWTutil jwTutil;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {


        String path = request.getServletPath();

        // Don't validate JWT for login
        if (path.equals("/auth/token")) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        String token = null;
        String username = null;

        boolean hasBearerToken = authHeader != null
                && authHeader.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length());

        try {
            if (hasBearerToken) {

                token = authHeader.substring(BEARER_PREFIX.length()).trim();

                System.out.println("token "+token);

                username = jwTutil.extractUsername(token);

                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                    // Load UserDetails for validation
                    UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

                    boolean valid = jwTutil.validateToken(token, userDetails, username);
                    logger.warn("validateToken=" + valid
                            + " | tokenUser=" + username
                            + " | detailsUser=" + userDetails.getUsername());


                    // Validate the token
                    if (valid) {


                        // Get the actual Users entity to set as principal
                        // This is important so that @AuthenticationPrincipal Users user works correctly
                        Users user = customUserDetailsService.getUserByUsername(username);

                        // Create authentication token with Users entity as principal (not UserDetails)
                        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                                user,  // ← Principal is now Users entity, not generic UserDetails
                                null,
                                userDetails.getAuthorities()
                        );

                        // Set all request related details
                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        logger.info("Authenticated " + username + " for " + request.getMethod() + " " + path);
                        SecurityContextHolder.getContext().setAuthentication(authToken);

                    }
                }
            }
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {
            SecurityContextHolder.clearContext();
            logger.debug("jwt exception " + e.getMessage());
        }

        // Call next filter
        filterChain.doFilter(request, response);

    }
}
