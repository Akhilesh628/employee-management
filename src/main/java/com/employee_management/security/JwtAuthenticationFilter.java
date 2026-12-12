package com.employee_management.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        //  // Step 1: Request se Authorization header lena
        final String authHeader = request.getHeader("Authorization");

        //// Step 2: Check karna JWT token hai ya nahi
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // // Step 3: Header se JWT token nikalna
            String token = authHeader.substring(7);
            // Step 4: Token se username nikalna
            String username = jwtService.extractUsername(token);
            // Step 5: Check karna user already authenticated toh nahi
                  // username null nhi hona chahiye aur current user already login/authenticated nahi hona chahiye.
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
             // // Step 6: Database se user details lena
                UserDetails userDetails =
                        userDetailsService.loadUserByUsername(username);
                  //// Step 7: JWT token validate karna
                if (jwtService.isTokenValid(token, userDetails)) {
                     // Step 8: User ko authenticate karna,      // Step 8: Authentication object banana
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );
                      // Step 9: Authentication object ko SecurityContext me set karna
                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );
                    // Step 10: User ko authenticated mark karna
                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                }
            }

        } catch (Exception ex) {
            SecurityContextHolder.clearContext();
        }
        // Step 11: Request ko next filter par bhejna
        filterChain.doFilter(request, response);
    }
}
