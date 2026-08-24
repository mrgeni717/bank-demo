package com.bankdemo.auth;

import com.bankdemo.customer.Customer;
import com.bankdemo.customer.CustomerService;
import com.bankdemo.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final CustomerService customerService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthController(CustomerService customerService,
                           JwtService jwtService,
                           AuthenticationManager authenticationManager) {
        this.customerService = customerService;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        Customer customer = customerService.register(
                request.fullName(), request.email(), request.nationalId(), request.password());

        String token = jwtService.generateToken(customer.getEmail(), customer.getId());
        return ResponseEntity.ok(AuthResponse.of(token, customer.getId(), customer.getEmail()));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        UserDetails principal = (UserDetails) authentication.getPrincipal();
        Long customerId = ((com.bankdemo.security.CustomerUserDetails) principal).getCustomer().getId();

        String token = jwtService.generateToken(principal.getUsername(), customerId);
        return ResponseEntity.ok(AuthResponse.of(token, customerId, principal.getUsername()));
    }
}
