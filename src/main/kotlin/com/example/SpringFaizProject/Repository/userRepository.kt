package com.example.SpringFaizProject.Repository

import com.example.SpringFaizProject.Data.user
import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.security.core.userdetails.User


/*
This interface is basically for the user data class
since every use will have its own ObjectId and it will be different for every user
*/


interface userRepository : MongoRepository<user, ObjectId>{
    fun findByEmail(email: String) : user?

}