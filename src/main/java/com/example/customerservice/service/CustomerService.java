package com.example.customerservice.service;

import com.example.customerservice.dto.CustomerPatchRequest;
import com.example.customerservice.dto.CustomerRequest;
import com.example.customerservice.entity.Customer;
import com.example.customerservice.exception.ResourceNotFoundException;
import com.example.customerservice.repository.CustomerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CustomerService {
    private final CustomerRepository repo;

    public CustomerService(CustomerRepository repo) { this.repo = repo; }

    public Customer create(Customer c) { return repo.save(c); }

    public Customer get(UUID id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }

    public Page<Customer> search(String name, Pageable pageable) {
        return (name == null || name.isBlank()) ? repo.findAll(pageable)
                : repo.findByNameContainingIgnoreCase(name, pageable);
    }

    public Customer update(UUID id, CustomerRequest req) {
        Customer c = get(id);
        c.setName(req.getName());
        c.setEmail(req.getEmail());
        c.setPhone(req.getPhone());
        return repo.save(c);
    }

    public Customer patch(UUID id, CustomerPatchRequest req) {
        Customer c = get(id);
        if (req.getName() != null) c.setName(req.getName());
        if (req.getPhone() != null) c.setPhone(req.getPhone());
        return repo.save(c);
    }

    public void delete(UUID id) { repo.deleteById(id); }
}
