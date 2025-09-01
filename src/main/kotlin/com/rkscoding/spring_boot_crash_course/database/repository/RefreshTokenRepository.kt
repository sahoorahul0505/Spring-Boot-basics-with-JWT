package com.rkscoding.spring_boot_crash_course.database.repository

import com.rkscoding.spring_boot_crash_course.database.model.RefreshToken
import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository


@Repository
interface RefreshTokenRepository : MongoRepository<RefreshToken, ObjectId> {

    fun findByUserIdAndHashedToken(userId: ObjectId, hashedToken: String): RefreshToken?
    fun deleteByUserIdAndHashedToken(userId : ObjectId, hashedToken : String)

}