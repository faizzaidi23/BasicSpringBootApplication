package com.example.SpringFaizProject.Repository

import com.example.SpringFaizProject.Data.Note
import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository


/*
This declares an interface. An interface is like a contract or a blueprint for a class
but here in this casse we do not have to write the class by ourselves.
The spring data framework will automatically create an object that follows this contract
*/

// we have to create a new repository for each data class we can not manage all the dataclasses in a single repo

interface NoteRepository : MongoRepository<Note, ObjectId>{
    fun findByOwnerId(ownerId: ObjectId):List<Note>

    /*
     MongoRepository<Note, ObjectId>
    This is where the magic happens. By "extending" MongoRepository, you are telling Spring: "I want you to create a complete set of tools for managing my notes in MongoDB."

    The two items in the angle brackets < > specify:

    Note: The type of data this repository will manage (from your first file).

    ObjectId: The data type of the ID for each Note (the @Id field we discussed).

    */
}



/*
How to Use Them for Other Classes
Let's imagine you create a User class, but this time its ID is a simple String.

The Data Class:

Kotlin

@Document("users")
data class User(
    val email: String,
    @Id val userId: String // The ID is a String here
)
The Repository:
For this User class, your repository definition would look like this:

Kotlin

interface UserRepository : MongoRepository<User, String> {
    // ... custom user queries would go here
}
*/