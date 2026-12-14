package com.vmaq.finance.Model;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.vmaq.finance.entity.Customer;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LoanMasterModel {

    private Integer id;

    private String loanNo;

    private String loanType;

    private BigDecimal loanAmount;

    private BigDecimal principalAmount;

    private BigDecimal interestRate;

    private Integer installment;

    private String status;

    private String createdBy;

    private Date createdDate;

    private Integer customerId;

    // Accepts both "customerId": 1 and "customer": { "id": 1 } in POST/PUT bodies.
    private Customer customer;

    private List<LoanTransactionModel> loanTransactions;


    // Getters and Setters

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getLoanNo() {
        return loanNo;
    }

    public void setLoanNo(String loanNo) {
        this.loanNo = loanNo;
    }

    public String getLoanType() {
        return loanType;
    }

    public void setLoanType(String loanType) {
        this.loanType = loanType;
    }

    public BigDecimal getLoanAmount() {
        return loanAmount;
    }

    public void setLoanAmount(BigDecimal loanAmount) {
        this.loanAmount = loanAmount;
    }

    public BigDecimal getPrincipalAmount() {
        return principalAmount;
    }

    public void setPrincipalAmount(BigDecimal principalAmount) {
        this.principalAmount = principalAmount;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }

    public Integer getInstallment() {
        return installment;
    }

    public void setInstallment(Integer installment) {
        this.installment = installment;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
        if (customer != null && customer.getId() != null) {
            this.customerId = customer.getId();
        }
    }

    public List<LoanTransactionModel> getLoanTransactions() {
        return loanTransactions;
    }

    public void setLoanTransactions(
            List<LoanTransactionModel> loanTransactions) {
        this.loanTransactions = loanTransactions;
    }
}