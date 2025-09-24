package com.example.ClubExpenseManager.authenticationProviders;

import com.example.ClubExpenseManager.token.JwtAuthenticationToken;
import com.example.ClubExpenseManager.utils.JWTUtil;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.Set;

public class JWTAuthenticationProvider implements AuthenticationProvider {
    private JWTUtil jwtUtil;
    private UserDetailsService userDetailsService;

    // Constructor injection of dependency
    public JWTAuthenticationProvider(JWTUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String token = ((JwtAuthenticationToken) authentication).getToken();

        String username = jwtUtil.validateAndExtractUsername(token);

        if (username == null) {
            throw new BadCredentialsException("Invalid JWT Token");
        }

        // Extract roles from token
        Set<GrantedAuthority> authorities = jwtUtil.getRolesFromToken(token);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        return new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return JwtAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
