package com.rkscoding.spring_boot_crash_course.security

import com.rkscoding.spring_boot_crash_course.database.model.RefreshToken
import com.rkscoding.spring_boot_crash_course.database.model.User
import com.rkscoding.spring_boot_crash_course.database.repository.RefreshTokenRepository
import com.rkscoding.spring_boot_crash_course.database.repository.UserRepository
import org.bson.types.ObjectId
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.security.MessageDigest
import java.time.Instant
import java.util.Base64

@Service // Marks this class as a Spring Service (business logic layer)
class AuthService(
    private val jwtService: JwtService, // To generate/validate JWTs
    private val userRepository: UserRepository, // MongoDB repository for users
    private val hashEncoder: HashEncoder, // For bcrypt hashing passwords
    private val refreshTokenRepository: RefreshTokenRepository // For storing refresh tokens securely
) {

    // Data class to hold both tokens as a pair
    data class TokenPair(
        val accessToken: String,
        val refreshToken: String
    )

    // ---------------------- REGISTER ----------------------
    fun register(email: String, password: String): User {

        // Check if email already exists in DB
        val user = userRepository.findByEmail(email = email.trim())
        if (user != null){
            throw ResponseStatusException(HttpStatus.CONFLICT, "A user with that email already exists.")
        }

        // Save user with hashed password
        return userRepository.save(
            User(
                email = email,
                hashedPassword = hashEncoder.encoder(password) // bcrypt hash
            )
        )
    }

    // ---------------------- LOGIN ----------------------
    fun login(email: String, password: String): TokenPair {

        // Find user by email
        val user = userRepository.findByEmail(email)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND,"Email does not exist in database.")

        // Compare raw password with stored hash
        if (hashEncoder.matches(password, user.hashedPassword).not()) {
            throw BadCredentialsException("Invalid credential.")
        }

        // Generate new JWT tokens
        val newAccessToken = jwtService.generateAccessToken(user.id.toHexString())
        val newRefreshToken = jwtService.generateRefreshToken(user.id.toHexString())

        // Store refresh token securely in DB
        storeRefreshToken(userId = user.id, rawRefreshToken = newRefreshToken)

        // Return both tokens
        return TokenPair(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken
        )
    }

    // ---------------------- REFRESH TOKEN ----------------------
    @Transactional // Makes DB changes atomic (all succeed or all fail)
    fun refreshTheToken(refreshToken: String): TokenPair {

        // Validate token format and type
        if (jwtService.validateRefreshToken(refreshToken).not()) {
            throw ResponseStatusException(HttpStatusCode.valueOf(401), "Invalid refresh token")
        }

        // Extract user ID from token
        val userId = jwtService.getUserIdFromToken(refreshToken)

        // Ensure user actually exists
        val user = userRepository.findById(ObjectId(userId)).orElseThrow {
            throw ResponseStatusException(HttpStatusCode.valueOf(401), "Invalid refresh token")
        }

        // Hash the refresh token before checking DB (never store raw tokens!)
        val hashedToken = hashToken(refreshToken)

        // Verify that the refresh token is stored and valid
        refreshTokenRepository.findByUserIdAndHashedToken(userId = user.id, hashedToken = hashedToken)
            ?: throw ResponseStatusException(
                HttpStatusCode.valueOf(401),
                "Refresh token not recognized (maybe used or expired)"
            )

        // Delete old refresh token (so it cannot be reused)
        refreshTokenRepository.deleteByUserIdAndHashedToken(userId = user.id, hashedToken = hashedToken)

        // Issue new tokens
        val newAccessToken = jwtService.generateAccessToken(userId = userId)
        val newRefreshToken = jwtService.generateRefreshToken(userId = userId)

        // Store new refresh token securely
        storeRefreshToken(userId = user.id, rawRefreshToken = newRefreshToken)

        return TokenPair(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken
        )
    }


    // ---------------------- HELPERS ----------------------

    // Hash refresh token with SHA-256 before storing (raw tokens never go in DB)
    private fun hashToken(token: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(token.encodeToByteArray())
        return Base64.getEncoder().encodeToString(hashBytes)
    }

    // Store refresh token with expiry time
    private fun storeRefreshToken(userId: ObjectId, rawRefreshToken: String) {
        val hashedToken = hashToken(rawRefreshToken)
        val expiryMs = jwtService.refreshTokenValidityMs
        val expiresAt = Instant.now().plusMillis(expiryMs)

        refreshTokenRepository.save(
            RefreshToken(
                userId = userId,
                expiresAt = expiresAt,
                hashedToken = hashedToken
            )
        )
    }
}



















