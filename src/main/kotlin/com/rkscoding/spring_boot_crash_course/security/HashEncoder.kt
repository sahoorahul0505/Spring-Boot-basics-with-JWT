package com.rkscoding.spring_boot_crash_course.security

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component


@Component // Marks this class as a Spring bean (auto-discovered and managed by Spring)
class HashEncoder {

    // Use Spring Security's BCryptPasswordEncoder for hashing passwords
    private val bcrypt = BCryptPasswordEncoder() // Algorithm for hashing raw password [bcrypt]

    // Encode (hash) a raw password string
    fun encoder(raw: String): String { // encoder takes the raw password and encodes it into hashed
        return bcrypt.encode(raw)
    }

    // Compare raw password with a previously hashed password
    fun matches(raw: String, hash: String): Boolean {
        return bcrypt.matches(raw, hash)
    }
}