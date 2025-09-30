package com.example.SpringFaizProject.Controllers

import com.example.SpringFaizProject.Data.Note
import com.example.SpringFaizProject.Repository.NoteRepository
import org.bson.types.ObjectId
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.Instant


// Post http://localhost:8081/notes
// Get http://localhost:8081/notes?ownerId=123
// DELETE http://localhost:8081/notes/123



@RestController  // This annotation tells spring that this class is a controller responsible for handling incoming web requests and sending back data like the json directly
@RequestMapping("/notes") // this setts the base url for this controller it means all api endpoints defined in this class will start with /notes
/*
So, @RequestMapping("/notes") is the single, consistent entry point your Android app uses to communicate
 with the server for all note-related actions. It's the bridge between your app's user interface and your cloud database.
*/
class NoteController(private val notesRepository: NoteRepository) {

    /*
    the data class NoteRequest is a blueprint that defines the exact structure of the data
    your android app must send to the server when it wants to create or update a note
    */

    /*
    this is different from the note.kt because

    this is used to define the exact format of the data our android app must send  to the server


    but that note.kt is used to perfectly represent how a note is stored in the mongoDb database

    Used for incoming communication from your app to the server.
    */
    data class NoteRequest(
        val id: String?,
        val title: String,
        val content: String,
        val color: Long,
        // val ownerId: String  --->commented this out when working with postman because mongodb will generate  this thing for me by itself
        // in actual the mongodb will not create the owner id by itself it will only generate the note Id by itself
        // we are commenting this out for the postman testing because there is no real user logged in . we are manually sending request from postman so the server does not know who is the real owner. By commenting it out we are temporarily simplifying the code to test the basic save functionality without needing a real user
    )

    /*
    The noteResponse class is a template for the clean, safe data that server sends back to the app

    It hides sensitive or unnecessary information. Notice that NoteResponse does not include the ownerId.
    Your app's user interface doesn't need to know the owner's ID for every note
    it displays, so the server doesn't send it. This prevents exposing internal user IDs
    */
    data class NoteResponse(
        val id: String,
        val title: String,
        val content: String,
        val color: Long,
        val createdAt: Instant
    )

    @PostMapping
            /*
            This annotation marks the function as the designated handler  for the HTTP POST requests. In web APIs,
            POST  is the standard method for sending data to a server to create or update a resource.
            so when we want to save a note we just tap the save button and this post request is initiated
            */
    fun save(@RequestBody body: NoteRequest): NoteResponse {

        val ownerId= SecurityContextHolder.getContext().authentication.principal as String
        val note = notesRepository.save( /*
            this save function is a build in method that we get for free from the spring data mongoDb it is not we write ourselves

            When you wrote this line in your NoteRepository file:
            interface NoteRepository : MongoRepository<Note, ObjectId>

            You were essentially telling your "librarian" interface to inherit a standard set of tools. The MongoRepository automatically provides essential functions like:

            .save(): To create or update an item.

            .findById(): To find one item by its ID.

            .findAll(): To get all items.

            .deleteById(): To delete an item.
         */

            /*
            The whole point of this function is to convert the simple NoteRequest
            from the app into the detailed, internal Note object that the database understands.
            */
            Note(
                id = body.id?.let { ObjectId(it) } ?: ObjectId.get(),
                title = body.title,
                content = body.content,
                color = body.color,
                createdAt = Instant.now(),
                ownerId = ObjectId(ownerId) // Creates a placeholder ID for testing
            )
        )

        return note.toResponse()
        /*
        this .toResponse ---> this function's only job is to convert the internal Note object into the clean, public facing NoteResponse object it,
        turns the ObjectId into a simple string
        copies over the title,content and color
        leaves out the ownerId for security

        return this keyword sends the newly created NoteResponse object back over the internet to the android app
        */
    }

    @GetMapping
    fun findByOwnerId(
        //@RequestParam(required = true) ownerId: String--->This got commented when I coded the authentication  using register and login


    ): List<NoteResponse> {

        val ownerId= SecurityContextHolder.getContext().authentication.principal as String
        return notesRepository.findByOwnerId(ObjectId(ownerId)).map {
            it.toResponse()
        }
    }

    @DeleteMapping(path=["/{id}"])
    fun deleteById(@PathVariable id: String){
        val note=notesRepository.findById(ObjectId(id)).orElseThrow(){
            IllegalArgumentException("Note not found with id: $id")
        }
        val ownerId= SecurityContextHolder.getContext().authentication.principal as String
        if(note.ownerId.toHexString()== ownerId){
            notesRepository.deleteById(ObjectId(id))
        }

    }

    private fun Note.toResponse(): NoteResponse {
        return NoteResponse(
            id = id.toHexString(),
            title = title,
            content = content,
            color = color,
            createdAt = createdAt
        )
    }
}