package com.example.SpringFaizProject.Data

import org.bson.types.ObjectId
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document


// hash("hello")--->7988sdfsdfdsfsdfdjjk23jkjk---->this is jibrish and this jibrish will  be compared whenever someone wants to log in in the application

@Document("users")
data class user(

    val email:String,
    val hashedPassword: String, // it is just an one way function
    @Id val id: ObjectId = ObjectId()
)
