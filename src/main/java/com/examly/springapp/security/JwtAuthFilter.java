package com.examly.springapp.security;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.examly.springapp.service.CustomUserDetailsService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    private boolean isPublicPath(HttpServletRequest request) {
        String path = request.getServletPath();
        // only skip auth for login/register and preflight
        if (HttpMethod.OPTIONS.matches(request.getMethod())) return true;
        if ("/api/auth/login".equals(path) && "POST".equalsIgnoreCase(request.getMethod())) return true;
        if ("/api/auth/register".equals(path) && "POST".equalsIgnoreCase(request.getMethod())) return true;
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        if (isPublicPath(request)) {
            chain.doFilter(request, response);
            return;
        }

        final String header = request.getHeader("Authorization");
        String token = null;
        String username = null;

        if (header != null && header.startsWith("Bearer ")) {
            token = header.substring(7);
            try {
                username = jwtUtil.getUsernameFromToken(token);
            } catch (Exception ignored) {
            }
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails ud = userDetailsService.loadUserByUsername(username);

            if (jwtUtil.validateToken(token, ud.getUsername())) {
                // Prefer role from token; fallback to DB
                SimpleGrantedAuthority authority;
                try {
                    String role = jwtUtil.getRoleFromToken(token); // e.g. MEMBER/TRAINER/ADMIN
                    if (role == null || role.isBlank()) {
                        authority = ud.getAuthorities().stream()
                                .findFirst()
                                .map(a -> new SimpleGrantedAuthority(a.getAuthority()))
                                .orElse(new SimpleGrantedAuthority("ROLE_MEMBER"));
                    } else {
                        authority = new SimpleGrantedAuthority("ROLE_" + role);
                    }
                } catch (Exception ex) {
                    authority = ud.getAuthorities().stream()
                            .findFirst()
                            .map(a -> new SimpleGrantedAuthority(a.getAuthority()))
                            .orElse(new SimpleGrantedAuthority("ROLE_MEMBER"));
                }

                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(ud, null, List.of(authority));
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }

        chain.doFilter(request, response);
    }
}
