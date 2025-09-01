package com.rkscoding.spring_boot_crash_course.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component // Marks this class as a Spring-managed bean (detected automatically during component scan)
class JwtAuthFilter(private val jwtService: JwtService) : OncePerRequestFilter() {

    // OncePerRequestFilter ensures this filter runs only once per request
    override fun doFilterInternal(
        request: HttpServletRequest, // Incoming HTTP request
        response: HttpServletResponse, // Outgoing HTTP response
        filterChain: FilterChain // The chain of filters that process the request
    ) {

        // Extract the "Authorization" header from the request
        val authHeader = request.getHeader("Authorization")

        // Check if header exists and starts with "Bearer " (standard prefix for JWTs)
        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            // Validate token using JwtService
            if (jwtService.validateAccessToken(token = authHeader)) {

                // Extract user ID (or username) from the token
                val userId = jwtService.getUserIdFromToken(token = authHeader)

                // Create an Authentication object recognized by Spring Security
                val auth = UsernamePasswordAuthenticationToken(
                    userId, // principal (usually userId or username)
                    null,  // no credentials needed since JWT is already validated
                    emptyList() // authorities/roles (empty in this example)
                )

                // Set the authentication globally so controllers know who the user is
                SecurityContextHolder.getContext().authentication = auth
            }
        }

        // Continue the filter chain (let the request proceed to the next filter/controller)
        filterChain.doFilter(request, response)
    }
}














