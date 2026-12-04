package com.nagarro.jpa.repo;

import com.nagarro.jpa.domain.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VendorRepository extends JpaRepository<Vendor, Integer> {
    Vendor findByVendorNumber(int vendorNumber);
}
