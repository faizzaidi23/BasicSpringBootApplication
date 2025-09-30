package com.example.SpringFaizProject.security

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain



/*
The purpose of this securityConfig class is to define the basic security rules for the spring boot application.
it acts as a gatekeeper. Every single request that comes into the application for example from postman must first pass through the rules defined here before it can reach the code that interacts with the mongodb database


right now this is vary basic it disables a couple of default security features to make it easier to build a modern
stateless api but it ddoes not yet add the rules about who is allowed to do what like the authentication and the authorization
*/



/*
    Configuration--->>


    this is one of the most importawnt anotations is rpring
    it tell sthe spring framework that
    "this class is source of configuration"  when your applicatoin starts spring will
    scan for classes with this annotation and use them to set up
    the application's context and define how different parts should
    work together in this case it is defining how the security should work




    When you start your Spring Boot application, it goes through a setup phase. During this phase, it needs to build and connect all the essential parts (which Spring calls "Beans") that your application will need to function.

    The @Configuration annotation is a marker. It tells Spring:

    "Hey Spring! This class is a blueprint. Look inside it for methods marked with @Bean. Run those methods once during the startup process to create the objects I need."
*/


@Configuration
class securityConfig {

    @Bean // it is just an instance of a class that spring boot manages for us.Bean is a fundamental building block of a spring application. it is an object that is created, managed and wired together by the spring container rather you create it manually with val myObject = MyClass()
    // when the bean annotation is placed on a method. It tells the spring when you see this method I want you to run it. The object that this method returns is a spring bean. Please manage this object for me and make it available to other parts of the application that might need it. Here the object being created is the main security rule set i.e the SecurityFilterChain
    fun filterChain(httpSecurity: HttpSecurity): SecurityFilterChain{
        return httpSecurity
            .csrf{csrf -> csrf.disable()}
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .build()
    }
}

/*
What the above function is doing---->


fun filterChain-->The name of the method. It is a convention to name it like the filterChain or tthe securityFilterChain

(httpSecurity: HttpSecurity)---> This is a parameter. Spring is smart enough to see  that this method needs an HttpSecurity object to work, so it automatically provides one.
This httpSecurity object is a powerful builder that allows you to chain together commands to set up the security class


: SecurityFilterChain: This declares that the method must return an object
 of type SecurityFilterChain. A "filter chain" is literally a chain of security checks (filters)
 that a request must pass through.

return httpSecurity-->

this starts the processs of configurint the httpSecurity object using a builder pattern, where we chain the multiple method class together


.csrf {csrf->csrf.disable()}--->
this line disables a security feature classed CSRF (Cross-Site Request Forgery


.sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
------>

this is another crucial piece of configuration for a modern API.
What is session management--->
By default spring security creates and maintains a user session on the server
after a user logs in
it uses aa cookie to remember the user across multiple requests.
This is stateful because the server has to store the state of the user's session


why make it stateless---->


StateFul(The default)---->

The server remembers who you are after you log in
it creates a session for you and gives your browser a cookie
for the next request you just send the cookie and the server says... I remember you. It does not need the password again



StateLess(what we are configuring here)

The server has no memory of the past request
After the server responds to you it completely forgets who you are
because the server has no memory every time you send a new request you must include the full credentials (like with a special token) to prove who you are all over again

Why Choose Stateless?
The main reason is for scalability.

Imagine your application becomes very popular and you need ten servers to handle the traffic.

If your application is stateful, a user's request must always go back
to the exact same server that remembers their session. Routing traffic this way is complex.

If your application is stateless,
a user's request can go to any of the ten servers.
 Since no server needs to remember anything,
 any available server can handle the request, check the token,
 and do the work. This is much simpler and more efficient.




COOKIE---->
what is a cookie--->

A cookie is a very small text file that a website asks your web browser like chrome, firefox or the safari to store on the computer
This is like a website's way of taking a quick note about you..

The main purpose of a cookie is to remember you and the your activity.
since websites are stateless in themselves. the use cookies to keep a track of the visitors

*/