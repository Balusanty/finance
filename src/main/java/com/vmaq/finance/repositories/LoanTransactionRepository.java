package com.vmaq.finance.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vmaq.finance.entity.LoanTransaction;

public interface LoanTransactionRepository
        extends JpaRepository<LoanTransaction, Integer> {

    List<LoanTransaction> findByLoanMasterId(Integer loanMasterId);
}
