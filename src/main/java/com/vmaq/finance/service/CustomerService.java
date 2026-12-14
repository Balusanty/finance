
package com.vmaq.finance.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vmaq.finance.entity.Customer;
import com.vmaq.finance.Model.CustomerModel;
import com.vmaq.finance.repositories.CustomerRepository;

@Service
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    // GET all customers
    public List<CustomerModel> getAll() {

        List<CustomerModel> cusreslist = new ArrayList<>();

        List<Customer> cusList = repository.findAll();

        for (Customer cus : cusList) {
            cusreslist.add(converttoCustomerModel(cus));
        }

        return cusreslist;
    }

    // GET customer by ID
    public CustomerModel getById(Integer id) {

        Customer cus = repository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException("Customer not found: " + id));

        return converttoCustomerModel(cus);
    }
    
    // POST: Add customer with manually assigned primary key
    @Transactional
    public CustomerModel save(CustomerModel cus) {

        if (cus.getId() == null) {
            throw new IllegalArgumentException(
                    "Customer ID is required");
        }

        if (repository.existsById(cus.getId())) {
            throw new IllegalArgumentException(
                    "Customer ID already exists: " + cus.getId());
        }

        Customer customer = converttoCustomer(cus);

        Customer saved = repository.save(customer);

        return converttoCustomerModel(saved);
    }

    // PUT: Update existing customer
    @Transactional
    public CustomerModel update(Integer id, CustomerModel customer) {

        Customer existing = repository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException("Customer not found: " + id));

        existing.setAddress(customer.getAddress());
        existing.setEmail(customer.getEmail());
        existing.setCustomerName(customer.getCustomerName());
        existing.setPhoneNo(customer.getPhoneNo());
        existing.setLoanCount(customer.getLoanCount());

        Customer updated = repository.save(existing);

        return converttoCustomerModel(updated);
    }

    // DELETE: Delete customer
    @Transactional
    public void delete(Integer id) {

        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Customer not found: " + id);
        }

        repository.deleteById(id);
    }

    // Convert Entity to Model
    public CustomerModel converttoCustomerModel(Customer cus) {

        CustomerModel model = new CustomerModel();

        model.setId(cus.getId());
        model.setAddress(cus.getAddress());
        model.setEmail(cus.getEmail());
        model.setCustomerName(cus.getCustomerName());
        model.setPhoneNo(cus.getPhoneNo());
        model.setLoanCount(cus.getLoanCount());

        // Do not return the password in the API response.

        return model;
    }

    // Convert Model to Entity
    public Customer converttoCustomer(CustomerModel cus) {

        Customer customer = new Customer();

        customer.setId(cus.getId());
        customer.setAddress(cus.getAddress());
        customer.setEmail(cus.getEmail());
        customer.setCustomerName(cus.getCustomerName());
        customer.setPhoneNo(cus.getPhoneNo());
        customer.setLoanCount(cus.getLoanCount());
       

        return customer;
    }
}
