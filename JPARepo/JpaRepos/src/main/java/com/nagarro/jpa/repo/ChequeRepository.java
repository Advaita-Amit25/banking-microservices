package com.nagarro.jpa.repo;

import com.nagarro.jpa.domain.ChequePayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChequeRepository extends JpaRepository<ChequePayment, Integer> {
}
