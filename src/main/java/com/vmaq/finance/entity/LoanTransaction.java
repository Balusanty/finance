package com.vmaq.finance.entity;

import java.io.Serializable;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonBackReference;

/**
 * The persistent class for the loan_transaction database table.
 * 
 */
@Entity
@Table(name="loan_transaction")
@NamedQuery(name="LoanTransaction.findAll", query="SELECT l FROM LoanTransaction l")
public class LoanTransaction implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	private int id;

	@Column(name="due_amount")
	private BigDecimal dueAmount;

	@Temporal(TemporalType.DATE)
	@Column(name="due_date")
	private Date dueDate;
	
	@Column(name = "principal_amount")
	private BigDecimal principalAmount;

	@Column(name = "interest_amount")
	private BigDecimal interestAmount;

	@Column(name = "paid_amount")
	private BigDecimal paidAmount;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "paid_date")
	private Date paidDate;

	private String status;

	//bi-directional many-to-one association to LoanMaster
	@ManyToOne
@JoinColumn(name="loan_id")
	@JsonBackReference
	private LoanMaster loanMaster;

	public LoanTransaction() {
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public BigDecimal getDueAmount() {
		return this.dueAmount;
	}

	public void setDueAmount(BigDecimal dueAmount) {
		this.dueAmount = dueAmount;
	}

	public Date getDueDate() {
		return this.dueDate;
	}

	public void setDueDate(Date dueDate) {
		this.dueDate = dueDate;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LoanMaster getLoanMaster() {
		return this.loanMaster;
	}

	public void setLoanMaster(LoanMaster loanMaster) {
		this.loanMaster = loanMaster;
	}
	public BigDecimal getPrincipalAmount() {
	    return principalAmount;
	}

	public void setPrincipalAmount(BigDecimal principalAmount) {
	    this.principalAmount = principalAmount;
	}

	public BigDecimal getInterestAmount() {
	    return interestAmount;
	}

	public void setInterestAmount(BigDecimal interestAmount) {
	    this.interestAmount = interestAmount;
	}

	public BigDecimal getPaidAmount() {
	    return paidAmount;
	}

	public void setPaidAmount(BigDecimal paidAmount) {
	    this.paidAmount = paidAmount;
	}

	public Date getPaidDate() {
	    return paidDate;
	}

	public void setPaidDate(Date paidDate) {
	    this.paidDate = paidDate;
	}

}