package com.nagarro.jpa.repo;

import com.nagarro.jpa.domain.ACHPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ACHPaymentRepository extends JpaRepository<ACHPayment, Integer> {
}
