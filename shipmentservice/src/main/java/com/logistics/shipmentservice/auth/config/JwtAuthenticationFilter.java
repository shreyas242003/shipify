package com.logistics.shipmentservice.auth.config;

import com.logistics.shipmentservice.auth.service.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    private UserDetailsServiceImpl userDetailsService;
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)throws ServletException, IOException {
        System.out.println("JWT Authentication Filter");
        String authHeader=request.getHeader("Authorization");
        //Search for Bearer
        if(authHeader!=null && authHeader.startsWith("Bearer")){

            String token=authHeader.substring(7);
            //Validate the token
            if(jwtUtils.validateToken(token)){
                System.out.println("Bearer Full");
                String username=jwtUtils.getUsernameFromToken(token);
                UserDetails userDetails=userDetailsService.loadUserByUsername(username);
                //This is authentication object required for spring because jwt is not enough
                //It is checked during every request
                UsernamePasswordAuthenticationToken authToken=
                        new UsernamePasswordAuthenticationToken(
                                userDetails,null,userDetails.getAuthorities()
                        );
                System.out.println("authToken"+ authToken);
                SecurityContextHolder.getContext().setAuthentication(authToken);

            }
        }
        filterChain.doFilter(request,response);
    }
}
