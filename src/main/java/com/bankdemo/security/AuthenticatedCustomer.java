package com.bankdemo.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthenticatedCustomer {

    public Long currentCustomerId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomerUserDetails userDetails)) {
            throw new IllegalStateException("No authenticated customer in the current security context");
        }
        return userDetails.getCustomer().getId();
    }
}
