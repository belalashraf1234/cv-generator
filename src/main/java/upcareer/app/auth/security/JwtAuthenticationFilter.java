package upcareer.app.auth.security;

import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;

import upcareer.app.auth.exception.OldTokenException;
import upcareer.app.auth.response.ErrorResponse;
import upcareer.app.auth.service.CustomUserDetailsService;
import upcareer.app.auth.util.JwtUtil;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
	private final JwtUtil jwtUtil;
	private final CustomUserDetailsService customUserDetailsService;

	private String allowedOrigins;

	public JwtAuthenticationFilter(
			JwtUtil jwtUtil,
			CustomUserDetailsService customUserDetailsService,
			@Value("${app.allowed-endpoint}") String allowedOrigins) {
		this.jwtUtil = jwtUtil;
		this.customUserDetailsService = customUserDetailsService;
		this.allowedOrigins = allowedOrigins;
	}

	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
        throws ServletException, IOException {    
    final String requestTokenHeader = request.getHeader("Authorization");
    String email = null;
    String role = null;
    String jwtToken = null;
    String requestURI = request.getRequestURI();

    // Check if the request URI matches any permitted URL using AntPathMatcher
    String[] endpointArray = allowedOrigins.split(",");
    List<String> permittedUrlsList = new java.util.ArrayList<>(Arrays.asList(endpointArray));  

    AntPathMatcher matcher = new AntPathMatcher();
    boolean isPublic = permittedUrlsList.stream().anyMatch(pattern -> matcher.match(pattern.trim(), requestURI));

    if (isPublic) {        
        chain.doFilter(request, response);        
        return;
    }    

    if (requestTokenHeader != null && requestTokenHeader.startsWith("Bearer ")) {     
        jwtToken = requestTokenHeader.substring(7);
        try {            
            email = jwtUtil.extractEmail(jwtToken);            
            role = jwtUtil.extractRole(jwtToken);            
        } catch (IllegalArgumentException e) {            
            ErrorResponse errorResponse = new ErrorResponse("You have to login to access all the resources");
            sendErrorResponse(response, errorResponse, HttpServletResponse.SC_BAD_REQUEST);
            return;
        } catch (ExpiredJwtException e) {            
            ErrorResponse errorResponse = new ErrorResponse("JWT has expired");
            sendErrorResponse(response, errorResponse, HttpServletResponse.SC_UNAUTHORIZED);
            return;
        } catch (OldTokenException e) {            
            ErrorResponse errorResponse = new ErrorResponse("JWT old");
            sendErrorResponse(response, errorResponse, HttpServletResponse.SC_UNAUTHORIZED);
            return;
        } catch (Exception e) {            
            ErrorResponse errorResponse = new ErrorResponse("You have to login to access all the resources");
            sendErrorResponse(response, errorResponse, HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
    } else {        
        ErrorResponse errorResponse = new ErrorResponse("You have to login to access all the resources");
        sendErrorResponse(response, errorResponse, HttpServletResponse.SC_BAD_REQUEST);
        return;
    }    

    if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {     
        UserDetails userDetails = this.customUserDetailsService.loadUserByEmailAndRole(email, role);        
        if (jwtUtil.validateToken(jwtToken)) {            
            UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                    new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());            
            usernamePasswordAuthenticationToken
                    .setDetails(new WebAuthenticationDetailsSource().buildDetails(request));            
            SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);            
        }
    }
    
    chain.doFilter(request, response);
}
	private void sendErrorResponse(HttpServletResponse response, ErrorResponse errorResponse, int status)
			throws IOException {
		response.setStatus(status);
		response.setContentType("application/json");
		ObjectMapper objectMapper = new ObjectMapper();
		response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
	}
}
