package com.bankdemo.customer;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerService(CustomerRepository customerRepository, PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Customer register(String fullName, String email, String nationalId, String rawPassword) {
        if (customerRepository.existsByEmail(email)) {
            throw new DuplicateCustomerException("An account with this email already exists");
        }
        if (customerRepository.existsByNationalId(nationalId)) {
            throw new DuplicateCustomerException("An account with this national ID already exists");
        }

        String passwordHash = passwordEncoder.encode(rawPassword);
        Customer customer = new Customer(fullName, email, nationalId, passwordHash);
        return customerRepository.save(customer);
    }
}
