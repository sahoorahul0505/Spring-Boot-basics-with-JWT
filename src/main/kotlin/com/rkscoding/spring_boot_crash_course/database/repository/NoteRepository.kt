package com.rkscoding.spring_boot_crash_course.database.repository

import com.rkscoding.spring_boot_crash_course.database.model.Note
import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository


interface NoteRepository :
    MongoRepository<Note, ObjectId> { // MongoRepository required type of data, and it's ID's type as well

    fun findByOwnerId(ownerId: ObjectId): List<Note>
}