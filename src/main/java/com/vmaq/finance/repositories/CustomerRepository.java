
package com.vmaq.finance.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import com.vmaq.finance.entity.Customer;

public interface CustomerRepository
        extends JpaRepository<Customer, Integer> {
}
