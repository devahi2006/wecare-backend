
package com.wecare.wecare_backend.filter;

import java.io.IOException;
import java.util.List;

import com.wecare.wecare_backend.entity.User;
import com.wecare.wecare_backend.repository.UserRepository;
import com.wecare.wecare_backend.service.JwtService;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository) {

        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    // Skip public endpoints and CORS preflight requests
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getServletPath();

        boolean skip =
                "OPTIONS".equalsIgnoreCase(request.getMethod())
                || path.equals("/api/users/register")
                || path.equals("/api/users/login");

        System.out.println(
                "JWT FILTER CHECK: "
                + request.getMethod()
                + " " + path
                + " | SKIP: " + skip
        );

        return skip;
    }

    // JWT authentication
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader =
                request.getHeader(HttpHeaders.AUTHORIZATION);

        System.out.println(
                "JWT FILTER PATH: " + request.getRequestURI()
        );

        System.out.println(
                "AUTH HEADER PRESENT: " + (authHeader != null)
        );

        // Allow requests without a token to continue.
        // Spring Security will reject unauthenticated protected requests.
        if (authHeader == null ||
                !authHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7).trim();

        if (token.isEmpty()) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Bearer token is empty"
            );
            return;
        }

        try {

            String email = jwtService.extractUsername(token);

            if (email == null || email.isBlank()) {
                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Invalid JWT subject"
                );
                return;
            }

            if (SecurityContextHolder.getContext()
                    .getAuthentication() == null) {

                User user = userRepository.findByEmail(email)
                        .orElse(null);

                if (user == null ||
                        !jwtService.isTokenValid(token, user)) {

                    SecurityContextHolder.clearContext();

                    response.sendError(
                            HttpServletResponse.SC_UNAUTHORIZED,
                            "Invalid or expired JWT token"
                    );
                    return;
                }

                String role = user.getRole();

                if (role == null || role.isBlank()) {
                    response.sendError(
                            HttpServletResponse.SC_FORBIDDEN,
                            "User role is missing"
                    );
                    return;
                }

                String authority = role.startsWith("ROLE_")
                        ? role
                        : "ROLE_" + role;

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                user,
                                null,
                                List.of(
                                        new SimpleGrantedAuthority(authority)
                                )
                        );

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

                System.out.println("JWT USER: " + email);
                System.out.println("JWT ROLE: " + authority);
                System.out.println(
                        "JWT AUTHENTICATED: "
                        + authentication.isAuthenticated()
                );
            }

        } catch (Exception e) {

            SecurityContextHolder.clearContext();

            System.out.println(
                    "JWT VALIDATION ERROR: "
                    + e.getClass().getSimpleName()
            );

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid or expired JWT token"
            );

            return;
        }

        filterChain.doFilter(request, response);
    }
}
