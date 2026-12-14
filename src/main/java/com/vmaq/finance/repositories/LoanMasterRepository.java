
package com.vmaq.finance.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import com.vmaq.finance.entity.LoanMaster;

public interface LoanMasterRepository
        extends JpaRepository<LoanMaster, Integer> {
}
