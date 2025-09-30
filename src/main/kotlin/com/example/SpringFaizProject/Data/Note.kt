package com.example.SpringFaizProject.Data

import org.bson.types.ObjectId
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant


@Document("notes")// this is an annotation from teh spring data mongodb library. it tells the program that any object reated from this notes class should be stored in the mongodb collection named notes
data class Note(
    val title:String,
    val content:String,
    val color:Long,
    val createdAt: Instant, // this stores the exact moment the note was created. The instant class from java's java.time library represents a specific point in the time on the UTC timeline, making it great for timestamps
    val ownerId: ObjectId,  // The ObjectId is mongodb's special data type for unique identifiers. By storing the ownerId here we can easily query the database to find all notes belonging to a specific user
    @Id val id: ObjectId =ObjectId.get()

    /*
    = ObjectId.get(): This is the most interesting part.
    It sets a default value. If you create a Note object
    without specifying an id, this code will automatically generate a new,
    unique ObjectId for it. This ensures every note you create
    has a unique ID from the moment it's created.
    */
)
