
package com.vmaq.finance.entity;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customer")
public class Customer implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "customer_name", length = 255)
    private String customerName;

    @Column(name = "email", length = 255)
    private String email;

    @JsonIgnore
    @Column(name = "password", length = 255)
    private String password;

    @Column(name = "loan_count")
    private int loanCount;

    @Column(name = "phone_no", length = 20)
    private String phoneNo;

    // Default constructor required by JPA
    public Customer() {
    }

    // Constructor for creating a customer
    public Customer(String customerName, String address,
                    String email, String password,
                    int loanCount, String phoneNo) {
        this.customerName = customerName;
        this.address = address;
        this.email = email;
        this.password = password;
        this.loanCount = loanCount;
        this.phoneNo = phoneNo;
    }

    // ID
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    // Address
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    // Customer name
    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    // Email
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Password
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Loan count
    public int getLoanCount() {
        return loanCount;
    }

    public void setLoanCount(int loanCount) {
        this.loanCount = loanCount;
    }

    // Phone number
    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }
}
