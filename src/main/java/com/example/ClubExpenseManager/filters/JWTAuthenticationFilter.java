package com.example.ClubExpenseManager.filters;

import com.example.ClubExpenseManager.dto.LoginRequest;
import com.example.ClubExpenseManager.utils.JWTUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.core.Authentication;
import jakarta.servlet.http.Cookie;

import java.io.IOException;
import java.util.Set;
import java.util.stream.Collectors;

public class JWTAuthenticationFilter extends OncePerRequestFilter {

    private final AuthenticationManager authenticationManager;
    private final JWTUtil jwtUtil; // contains token generation logic

    public JWTAuthenticationFilter(AuthenticationManager authenticationManager, JWTUtil jwtUtil){
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if(!request.getServletPath().equals("/sign-in")){
            filterChain.doFilter(request,response); //It passes the request and response to the next filter in the filter chain.
            //Without this line, the request will stop at the current filter and never reach your controller.
            return;
        }

        ObjectMapper objectMapper = new ObjectMapper(); //This is from the Jackson library, which Spring Boot uses internally for JSON (de)serialization.
        LoginRequest loginRequest = objectMapper.readValue(request.getInputStream(), LoginRequest.class);

        // creating authentication object
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword());
        // Delegate to AuthenticationManager
        Authentication authResult = authenticationManager.authenticate(authToken);

        if(authResult.isAuthenticated()){

            // Extract roles as Strings from authorities
            Set<String> roles = authResult.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toSet());

            String token = jwtUtil.generateToken(authResult.getName(), roles,15); //15mins
            response.setHeader("Authorization", "Bearer " + token);

            // return Refresh token along with short-lived token

            String refreshToken = jwtUtil.generateToken(authResult.getName(), roles, 7 * 24 * 60); //7day
            // Set Refresh Token in HttpOnly Cookie
            // we can also send it in response body but then client has to store it in local storage or in-memory
            Cookie refreshCookie = new Cookie("refreshToken", refreshToken);
            refreshCookie.setHttpOnly(true); //prevent javascript from accessing it
            refreshCookie.setSecure(true); // sent only over HTTPS
            refreshCookie.setPath("/refresh-token"); // Cookie available only for refresh endpoint
            refreshCookie.setMaxAge(7 * 24 * 60 * 60); // 7 days expiry
            response.addCookie(refreshCookie);

        }
    }
}


// short lived token can be vulnerable thats why it's expiry time is 15mins only
// refresh token is sent in cookie so it is safe in browser