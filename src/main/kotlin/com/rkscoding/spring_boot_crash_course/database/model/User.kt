package com.rkscoding.spring_boot_crash_course.database.model

import io.jsonwebtoken.security.Password
import org.bson.types.ObjectId
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

// hash
// hash("hello") -> 62jh2b7etop9qv23yv38vp8u

@Document("users")
data class User(
    @Id
    val id: ObjectId = ObjectId(),
    val email : String,
    val hashedPassword: String
)
