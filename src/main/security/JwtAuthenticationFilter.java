
package com.wecare.wecare_backend.filter;
import org.springframework.web.servlet.HandlerMapping;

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
@Override
protected boolean shouldNotFilter(HttpServletRequest request) {

    String path = request.getServletPath();

    System.out.println("JWT FILTER PATH: " + path);

    return path.equals("/api/users/register")
            || path.equals("/api/users/login");
}
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // Skip CORS preflight requests
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        // Read Authorization header
        String authHeader =
                request.getHeader(HttpHeaders.AUTHORIZATION);

        // Continue if no Bearer token is provided
        if (authHeader == null ||
                !authHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {
            // Extract email from JWT
            String email = jwtService.extractUsername(token);

            // Authenticate only if not already authenticated
            if (email != null &&
                    SecurityContextHolder.getContext()
                            .getAuthentication() == null) {

                // Find user in database
                User user = userRepository.findByEmail(email)
                        .orElse(null);

                if (user != null &&
                        jwtService.isTokenValid(token, user)) {

                    // Create Spring Security authentication
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    user,
                                    null,
                                    List.of(
                                        new SimpleGrantedAuthority(
                                            "ROLE_" + user.getRole()
                                        )
                                    )
                            );

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                } else {
                    response.sendError(
                            HttpServletResponse.SC_UNAUTHORIZED,
                            "Invalid JWT token"
                    );
                    return;
                }
            }

        } catch (Exception e) {
            SecurityContextHolder.clearContext();

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid or expired JWT token"
            );
            return;
        }

        filterChain.doFilter(request, response);
    }
}
