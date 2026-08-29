package com.employee.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
//import org.springframework.security.web.authentication.OncePerRequestFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService,
            CustomUserDetailsService userDetailsService) {

this.jwtService = jwtService;
this.userDetailsService = userDetailsService;

System.out.println("JwtAuthenticationFilter Bean Created");
}

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        System.out.println("\n========== JWT FILTER ==========");
        System.out.println("Request URI : " + request.getRequestURI());

        // Skip login and register APIs
		if (request.getRequestURI().startsWith("/api/auth")) {
		    System.out.println("Public API - Skipping JWT Filter");
		    filterChain.doFilter(request, response);
		    return;
		}
        
		/*String uri = request.getRequestURI();
		
		if (uri.startsWith("/api/auth")
		        || uri.startsWith("/swagger-ui")
		        || uri.startsWith("/v3/api-docs")) {
		
		    filterChain.doFilter(request, response);
		    return;
		}*/

        String authHeader = request.getHeader("Authorization");
        System.out.println("Authorization Header : " + authHeader);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("Bearer Token Not Found");
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);
        System.out.println("JWT Token : " + token);

        String username = jwtService.extractUsername(token);
        System.out.println("Username From Token : " + username);

        if (username != null &&
                SecurityContextHolder.getContext().getAuthentication() == null) {

            UserDetails userDetails =
                    userDetailsService.loadUserByUsername(username);

            System.out.println("User Found : " + userDetails.getUsername());
            System.out.println("Authorities : " + userDetails.getAuthorities());

            if (jwtService.isTokenValid(token, userDetails)) {

                System.out.println("Token Valid");

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities());

                authentication.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request));

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

                System.out.println("Authentication Stored Successfully");
            } else {
                System.out.println("Invalid Token");
            }
        }

        filterChain.doFilter(request, response);
    }
}