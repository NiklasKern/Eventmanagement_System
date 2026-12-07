package at.fhv.eventmangement.domain.repositories;

import at.fhv.eventmangement.domain.IDs.CustomerId;

import at.fhv.eventmangement.domain.model.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository {
    Customer save(Customer customer);

    Optional<Customer> findByContactInfoName(String name);
    Optional<Customer> findById(CustomerId id);
    boolean existsByContactInfoNameIgnoreCase(String name);
    List<Customer> findAll();
}
