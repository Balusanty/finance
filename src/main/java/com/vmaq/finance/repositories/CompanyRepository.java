package com.vmaq.finance.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vmaq.finance.entity.Company;

public interface CompanyRepository
        extends JpaRepository<Company, Integer> {

    Optional<Company> findFirstByOrderByIdAsc();
}
