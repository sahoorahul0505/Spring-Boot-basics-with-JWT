package com.rkscoding.spring_boot_crash_course.database.repository

import com.rkscoding.spring_boot_crash_course.database.model.User
import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface UserRepository : MongoRepository<User, ObjectId>  {

    fun findByEmail(email : String) : User?

}