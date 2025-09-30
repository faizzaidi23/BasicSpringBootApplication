package com.example.SpringFaizProject.security

import com.example.SpringFaizProject.Data.RefreshToken
import com.example.SpringFaizProject.Data.user
import com.example.SpringFaizProject.Repository.RefreshTokenRepository
import com.example.SpringFaizProject.Repository.userRepository
import org.apache.tomcat.util.net.openssl.ciphers.MessageDigest
import org.bson.types.ObjectId
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.core.userdetails.UserDetailsPasswordService
import org.springframework.security.core.userdetails.User as SpringUser
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

import java.time.Instant
import java.util.Base64
import kotlin.math.exp


@Service
class AuthService(
    private val jwtService: JwtService,
    private val userRepository: userRepository,
    private val hashEncoder: HashEncoder,
    private val refreshTokenRepository: RefreshTokenRepository
) {

    data class TokenPair(
        val accessToken:String,
        val refreshToken: String
    )

    fun register(email: String,password: String): user {
            return userRepository.save(
                user(
                    email=email,
                    hashedPassword=hashEncoder.encode(password)
                )
            )
    }

    fun login(email:String,password: String):TokenPair{
        val user= userRepository.findByEmail(email)
            ?:throw BadCredentialsException("This email does not exist")

        if(!hashEncoder.matches(password,user.hashedPassword)){
            throw BadCredentialsException("Invalid Credentials")
        }

        val newAccessToken= jwtService.generateAccessToken(user.id.toHexString())
        val newRefreshToken=jwtService.generatedRefreshToken(user.id.toHexString())


        storeRefreshToken(  userId = user.id, rawRefreshToken = newRefreshToken)

        return TokenPair(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken
        )

    }
             @Transactional
    fun refresh(refreshToken: String): TokenPair{
        if(!jwtService.validateRefreshToken(refreshToken)){
            throw IllegalArgumentException("Invalid refresh Token.")
        }

        val userId=jwtService.getUserIdFromToken(refreshToken)
        val user=userRepository.findById(ObjectId(userId)).orElseThrow{
            IllegalArgumentException("Invalid refresh TOken")
        }

        val hashed=hashToken(refreshToken)
        refreshTokenRepository.findByUserIdAndHashedToken(user.id,hashed)
            ?:throw IllegalArgumentException("Refresh token not recognized (maybe used or expired")
        refreshTokenRepository.deleteByUserIdAndHashedToken(user.id,hashed)

        val newAccessToken=jwtService.generateAccessToken(userId)
        val newRefreshToken=jwtService.generatedRefreshToken(userId)


        storeRefreshToken(user.id,newRefreshToken)

        return TokenPair(
            accessToken = newAccessToken,
            refreshToken=newRefreshToken
        )

    }

    private fun storeRefreshToken(userId: ObjectId,rawRefreshToken: String){
        val hashed=hashToken(rawRefreshToken)
        val expiryMs=jwtService.refreshTokenValidityMs
        val expiresAt= Instant.now().plusMillis(expiryMs)


        val refreshTokenEntity = RefreshToken(
            userId = userId,
            hashedToken = hashed,
            expiresAt = expiresAt
        )
        refreshTokenRepository.save(refreshTokenEntity)
    }


    private fun hashToken(token: String): String{
        val digest= java.security.MessageDigest.getInstance("SHA-256")
        val hashedBytes=digest.digest(token.encodeToByteArray())
        return Base64.getEncoder().encodeToString(hashedBytes)
    }
}