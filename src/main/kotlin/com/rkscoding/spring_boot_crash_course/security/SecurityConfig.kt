package com.rkscoding.spring_boot_crash_course.security

import jakarta.servlet.DispatcherType
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.HttpStatusEntryPoint
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@Configuration // Marks this class as a configuration class so Spring can pick it up
class SecurityConfig(
    private val jwtAuthFilter: JwtAuthFilter // Custom JWT filter injected by Spring
) {

    @Bean // Marks this method as returning a Spring Bean
    fun filterChain(httpSecurity: HttpSecurity): SecurityFilterChain {
        return httpSecurity

            // Disable CSRF because we are using JWT (stateless auth, not cookies/sessions)
            .csrf { csrf ->
                csrf.disable()
            }

            // Set session management to STATELESS so Spring won’t create sessions
            .sessionManagement {
                it.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            }

            // Configure which requests need authentication
            .authorizeHttpRequests { auth ->
                auth
                    // Allow anyone to access endpoints starting with /auth/
                    .requestMatchers("/auth/**") // all endpoints that in /auth/
                    .permitAll() // no need attach authorization header permit all

                    // Allow access for error and forward dispatcher types (e.g. error pages)
                    .dispatcherTypeMatchers( // check email or pass format
                        DispatcherType.ERROR,
                        DispatcherType.FORWARD
                    )
                    .permitAll()

                    // Any other request must be authenticated
                    .anyRequest() // else end points required authentication
                    .authenticated()
            }

            // Handle unauthorized requests by returning HTTP 401 (Unauthorized)
            .exceptionHandling { configurer ->
                configurer
                    .authenticationEntryPoint(HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
            }

            // Add our custom JWT filter before Spring's UsernamePasswordAuthenticationFilter
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter::class.java)

            // Build and return the SecurityFilterChain
            .build()
    }
}