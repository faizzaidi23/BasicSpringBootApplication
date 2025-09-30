package com.example.SpringFaizProject.security

import org.springframework.security.crypto.bcrypt.BCrypt
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component



/*
This file creates a reusable component for securely handling passwords in the spring app


BCryptPasswordEncoder---> This is one of the core classes from the spring security framewok used for hashing passwords with the BCrypt algorithm

*/

@Component // --> This is a spring framework annotation used to mark a class as a component that spring should manage
/*
in simpler terms this component is a label you put on a class to tell the spring manager
this is an important part of the app .please create an object from this class for me and keep it ready


When your notes app starts up, Spring scans all your code.
It looks for any class with the @Component label.
When it finds class HashEncoder, it does one simple thing:
 it creates a single, ready-to-use HashEncoder object
 and stores it in a special area often called the "Spring container.



This process of spring automatically creating and providing objects is called dependency injection
*/
class HashEncoder {  // we can give this class any name

    private val bCrypt = BCryptPasswordEncoder() // This is where the actual hashing tool is created and stored
          // here we are using private because we want to make the bCrypt objet accessible only from within the HashEncoder class itself.No other class in the entire application can see or use this bCrypt object directly
          // BCryptPasswordEncoder---> This is a constructor call, It tells the system to create a brand new object also called an instance from the BCryptEncoder class blueprint..
          // This new object contains all the complex logic and algorithms needed to perform BCrypt hashing and matching

    fun encode(raw: String): String=bCrypt.encode(raw)
            /*
            Above is a single line function and in kotlin a s single line function can be written using the equals sign which means return the result of the following expression


            we could also write this like


            fun encode(raw: String): String {
            return bCrypt.encode(raw)
}
            */
    fun matches(raw: String,hashed: String):Boolean=bCrypt.matches(raw,hashed)

    /*
    above is also a method of boolean type it just checks whether the password entered is same as the hashed password or it is different

    */


}