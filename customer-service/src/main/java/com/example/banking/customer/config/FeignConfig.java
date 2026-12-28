package com.example.banking.customer.config;

import org.springframework.cloud.openfeign.CircuitBreakerNameResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import feign.RequestInterceptor;

/*
 * Configuration File to Forward JWT token during Feign communication
* between 2 Microservices in the background
 */

@Configuration
public class FeignConfig {

	/**
	* Registers a Spring Bean for a Feign RequestInterceptor.
	* This interceptor automatically runs before every outgoing Feign client HTTP request,
	* allowing us to inspect or modify headers (such as forwarding security tokens).
	*/
	@Bean
	public RequestInterceptor jwtForwardingInterceptor() {
	 
	    // Return a lambda implementation of RequestInterceptor's apply(RequestTemplate template) method.
	    // The 'template' represents the outgoing HTTP request being constructed by Feign.
	    return template -> {
	 
	        // Retrieve the request attributes bound to the current execution thread.
	        // RequestContextHolder uses ThreadLocal to store details about the incoming HTTP request.
	        var attributes = RequestContextHolder.getRequestAttributes();
	 
	        // Ensure the request context exists and is a standard web/servlet request
	        // (avoids NullPointerException in background threads or non-web contexts).
	        if (attributes instanceof ServletRequestAttributes servlet) {
	 
	            // Extract the incoming HttpServletRequest and read its "Authorization" header
	            // (typically containing "Bearer <JWT_TOKEN>").
	            String authorization = servlet.getRequest().getHeader("Authorization");
	 
	            // Check if the incoming request actually included an Authorization header.
	            if (authorization != null) {
	 
	                // Copy the exact Authorization header (including the "Bearer " prefix)
	                // onto the outgoing Feign request template so the downstream service
	                // (e.g., Payment Service) receives the caller's identity and credentials.
	                template.header("Authorization", authorization);
	            }
	        }
	    };
	}
	
	@Bean
   public CircuitBreakerNameResolver circuitBreakerNameResolver() {

       return (clientName, target, method) ->
               clientName + "_" + method.getName();
   }
}
