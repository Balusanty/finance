package com.vmaq.finance.Model;

import java.math.BigDecimal;

public class CompanyModel {

    private Integer id;
    private String companyName;
    private BigDecimal depositeAmt;
    private BigDecimal profitAmt;

    public CompanyModel() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public BigDecimal getDepositeAmt() {
        return depositeAmt;
    }

    public void setDepositeAmt(BigDecimal depositeAmt) {
        this.depositeAmt = depositeAmt;
    }

    public BigDecimal getProfitAmt() {
        return profitAmt;
    }

    public void setProfitAmt(BigDecimal profitAmt) {
        this.profitAmt = profitAmt;
    }

    // Aliases used by the Angular login response model.
    public Integer getCompanyId() {
        return id;
    }

    public BigDecimal getDepositAmount() {
        return depositeAmt;
    }

    public BigDecimal getProfitAmount() {
        return profitAmt;
    }
}