package com.example.RealProject.service;

import com.example.RealProject.exception.CustomerAlreadyExistsException;
import com.example.RealProject.exception.CustomerNotFoundException;
import com.example.RealProject.model.Customer;
import com.example.RealProject.model.KycStatus;
import com.example.RealProject.repository.CustomerRepo;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepo customerRepo;

    public CustomerService(CustomerRepo customerRepo) {
        this.customerRepo = customerRepo;
    }

    public Customer getCustomer(String id) {
        return customerRepo.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
    }

    public Customer addCustomer(Customer customer) {
        // New customers always start KYC as PENDING, whatever the client sent.
        Customer toSave = customer.withKyc(customer.kyc().withStatus(KycStatus.PENDING));
        switch (customerRepo.saveIfAbsent(toSave)) {
            case DUPLICATE_ID -> throw new CustomerAlreadyExistsException("Customer already exists: " + toSave.id());
            case DUPLICATE_NIC -> throw new CustomerAlreadyExistsException("A customer with this NIC already exists");
            case SAVED -> { }
        }
        return toSave;
    }
}
