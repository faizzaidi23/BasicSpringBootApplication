package com.example.SpringFaizProject.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.util.Base64
import java.util.Date



/*
This file is responsible for creating secure digital id cards called the JSON WEB
tokens (JWTs) for users after they successfully log in .
It does not hash passwords instead it generates tokens that prove a user
is who they say they are for a certain period
*/


@Service
class JwtService(
    @Value("\${jwt.secret}") private val jwtService: String

    /*
    @Value("JWT_SERVICE_BASE64")--->

    This is a spring annotation that injects a value from an external configuration file like the application.properties file
    this is used to load your request key without it directly in the code , which is a critical security practice
    */
) {

    private val secretKey=Keys.hmacShaKeyFor(Base64.getDecoder().decode(jwtService))
    /*
    This line creates the secure key used to sign all the tokens

    Base64.getDecoder().decode(jwtService)--->
    The secret key from your configuration file is likely stored in Base64
    */

    private val accessTokenValidityMs = 15L*60L*1000L   // This is just for 15 mins

    val refreshTokenValidityMs=30L*24*60*60*1000L   // we have to set the time here  because we do not want the user access of the app if he just once logIns
    // The validity of the refreshToken here is 30 days

    private fun generateToken(
        userId: String,
        type:String,
        expiry: Long
    ):String{
        val now= Date()
        val expiryDate = Date(now.time+expiry)
        return Jwts.builder()
            .subject(userId)
            .claim("type",type)
            .issuedAt(now)
            .expiration(expiryDate)
            .signWith(secretKey,Jwts.SIG.HS256) // This means we have to sign this with the secret key and the algorithm used here will be this Jwts.SIG.HS256
            .compact()
    }


    /*
        The job of this function is to create a short lived access token .
        this is temporary pass or just like a movie ticket
        it proves who you are and grants you access to protected parts of the application but only for a short time i.e 15 minutes in this case


        return generateToken(userId, "access", accessTokenValidityMs)--->

        This line does not build the token itself instead it calls the general purpose generateToken function with very specific parameters
        userId-->The Id of the user this token is for
        access--> A custom claim we are adding to explicitly label this token's type as access. This is a crucial security measure to prevent different types of token from being used interchangeably
        accessTokenValidityMs--->The lifespan for this token




        The generate access token function is called at a very specific and important moment immediately after a user successfully authenticates typically bg logging in with a username and a password

        This access token acts like a temporary , digitally signed id card that we get after proving who the user is

        This accessToken is verified when the use gets in the app and goes to protected pages which are basically for the authenticated users like the myprofile page and something like that


        it is valid for 15 mins but we can refresh or get a new access token using the refresh token that mean the user will not have to reenter the username and the password everytime

    */
    fun generateAccessToken(userId: String): String{
        return generateToken(userId,"access",accessTokenValidityMs)
    }

    /*
     this function creates a special long lived token that keeps the user logging in without them needing to enter their password again and again

     Its sole purpose is to prove you are a member so you can get a new movie ticket i.e the access token when the old one expires. We do not show the membership card to get into the movie itself
     you only show it at the ticket counter
    */
    fun generatedRefreshToken(userId: String): String{
        return generateToken(userId,"refresh",refreshTokenValidityMs)
    }

    /*
    the job of this function is to inspect incoming accessToken and answer that is this real unexpired an correct


    it checks-->

    is this token's signature vali meaning it has not been tampered with
    has this token not expired
    is this token actually an access token and not a refresh token
    */

    fun validateAccessToken(token:String):Boolean{
        /*
        This is the most important check. It calls the helper function parseAlClaims, which does the heavy lifting of verifying the token's cryptographic signature
        and chek its expiration date.
        The elvis operator (?:) is a shortcut if parseAlClaims fails for any reason like the bad signature or expired etc. and returns null, this function immediately 
        */
        val claims=parseAlClaims(token)?:return false
        /*
        If the first check passes, we know the token is authentic. Now we need to check its purpose,
        This line looks inside the token's payload (claims) for the type field we added when we
        created it. If that field does not exist or is not a string it returns false,
        This ensures we do not accidentally accept a refresh token for access
        */
        val tokenType = claims["type"] as? String ?: return false

        /*
        This is the final verification. It compares the value of the tokenType variable to the string access. If they match, the function returns true.
        The token is valid and is the correct type. If not it returns false.
        */
        return tokenType == "access"
    }

    /*
    The validateRefreshToken function checks if a given token is a valid refresh token

    It is just like the long term membership checker for anything it does not check the  access token everytime
    It just checks the refresh token.
    The refresh token does not grant you the access for the app but if it is valid
    itt can issue you a new access token

    All the lines in this function have similar meaning just like the function above
    */
    fun validateRefreshToken(token: String):Boolean{
        val claims=parseAlClaims(token)?:return false
        val tokenType=claims["type"] as? String ?: return false
        return tokenType == "refresh"
    }

    // Authorization:<token>

    /*
    This next  function is the logical step that happens after a token has been successfully validated

    Once it is confirm that the access token is valid , this function will check the name of the user
    getUserIdFromToken function is the part that reads the name i.e the user ID off the ticket
    */
    fun getUserIdFromToken(token: String): String{
        /*
        This line first calls the parseAlClaims to verify and decode the token .
        If the token is invalid an exception will be thrown there will be no false type of thing.

        This is because if we have reached the point of asking who a token belongs to , we should already be sure it is valid.
        an invalid token here is an unexpected exception error and throwing an exception is a standard way to signal that something big occurred


        parseAlClaims(....)--> This is my own custorm private function . we defined this at the end of the class to handle the core logic of token verification in one place
        */
        val  claims=parseAlClaims(token) ?: return throw IllegalArgumentException("Invalid Token")

        /*claims.subject gets the user ID  from th token's payload*/
        return claims.subject
    }

    /*
    This is the private helper function that acts as the central security checkpoint for the entire service.
    All the other functions depend on this one to do the real work

    This function is the single source of truth for the token validation. Because it is private it can not  be called from anywhere else in the app.
     It is an internal tool used exclusively for the jwt service


     This function does the actual difficult work of cryptographic verification . By putting this logic in one place
     we ensure that every token is checked in the exact secure way , avoiding code
     repetition and potential  mistakes


     What are Claims--->
     A Claims object is simply the payload of a JWT. It is a collection of statements i.e claims that the token makes about a user or a subject

     In the JWT the payload is a JSON object with these claims. The jwt library takes the json and turns it into
     a convenient java/kotlin Claims object that we can easily work with in  the code e.g claims.subject
    */



    private fun parseAlClaims(token:String): Claims?{
        /*
        This line handles a standard convention. Tokens are usually sent in an Authorization
        header like Authorization:Bearer<token>.
        This code simply strips off the "Bearer " prefix to get the pure token string that the library can understand
        */
        val rawToken= if(token.startsWith("Bearer")){
            token.removePrefix("Bearer")
        }else token
        return try{
            /*
            This is the most critical section. The jjwt library is designed to throw an exception if anything is wrong with a token
            This try block attempts the dangerous operation of parsing it.
            */
            Jwts.parser() // Gets a new instance of the library's token parser
                /*
                This is the heart of the security. We are commanding the parser. You must usee the "secret key"
                to check the token's signature. This makes the token tamper-proof.
                If even a single character in the token was changed after it was created this check will fail
                */
                .verifyWith(secretKey)
                .build()// prepares the parser with the settings we have provided
                /*
                This is the moment of truth. The library takes the token string and performs all validations
                Does the signature match the payload  and the secret key.
                is the token expired.
                is it a well formed jwt
                if any of these fail, it throws an exception
                */
                .parseSignedClaims(token)
                /*
                If and only if all the above checks pass, this extracts the payload i.e the Claims object containing the user ID, type etc. and the try block returns it.
                */
                .payload
        }catch (e: Exception){
            /*
             This is the safely net. If the try block throws any kind of exception (SignatureException, ExpiredJwtException , etc)
             this catch block catches it. Instead of crashing the app, it simply returns null,
             This null value is a clean and simple signal to whatever function called parseAlClaims that the token is invalid
            */
            null
        }
    }

}