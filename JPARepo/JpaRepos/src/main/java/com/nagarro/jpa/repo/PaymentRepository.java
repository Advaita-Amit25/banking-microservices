package com.nagarro.jpa.repo;

import com.nagarro.jpa.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Integer> {
    Payment findByCustomerId(int customerId);

}
