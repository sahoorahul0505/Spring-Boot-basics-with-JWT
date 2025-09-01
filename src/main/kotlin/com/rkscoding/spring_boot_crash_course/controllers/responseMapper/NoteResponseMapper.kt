package com.rkscoding.spring_boot_crash_course.controllers.responseMapper

import com.rkscoding.spring_boot_crash_course.controllers.NoteController
import com.rkscoding.spring_boot_crash_course.controllers.NoteController.NoteResponse
import com.rkscoding.spring_boot_crash_course.database.model.Note


// mapper function or say extension function for NoteResponse because this will be used by io multiple places
fun Note.toResponse(): NoteController.NoteResponse {
    return NoteResponse(
        id = id.toHexString(), // convert object id to real string
        title = title,
        content = content,
        color = color,
        createdAt = createdAt
    )
}
