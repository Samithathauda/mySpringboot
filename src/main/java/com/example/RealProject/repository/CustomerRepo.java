package com.example.RealProject.repository;

import com.example.RealProject.model.Customer;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory customer store. Replace with a JPA repository once a database is added.
 */
@Repository
public class CustomerRepo {

    public enum SaveResult { SAVED, DUPLICATE_ID, DUPLICATE_NIC }

    private final Map<String, Customer> customersById = new HashMap<>();
    private final Map<String, String> idByNic = new HashMap<>();

    /** Saves the customer unless its id or NIC is already registered. */
    public synchronized SaveResult saveIfAbsent(Customer customer) {
        if (customersById.containsKey(customer.id())) {
            return SaveResult.DUPLICATE_ID;
        }
        String nicKey = normalizeNic(customer.nic());
        if (idByNic.containsKey(nicKey)) {
            return SaveResult.DUPLICATE_NIC;
        }
        customersById.put(customer.id(), customer);
        idByNic.put(nicKey, customer.id());
        return SaveResult.SAVED;
    }

    public synchronized Optional<Customer> findById(String id) {
        return Optional.ofNullable(customersById.get(id));
    }

    private static String normalizeNic(String nic) {
        return nic.toUpperCase(Locale.ROOT);
    }
}
