package com.nagarro.jpa.repo;

import com.nagarro.jpa.domain.Customer;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    @EntityGraph(attributePaths = {"fundAccount", "fboAccount"})
    Customer findByCustomerId(int customerId);


}
