package com.vmaq.finance.service;
import org.springframework.stereotype.Service;

import com.vmaq.finance.Model.CompanyModel;
import com.vmaq.finance.entity.Company;
import com.vmaq.finance.repositories.CompanyRepository;



@Service
public class CompanyService {

    private final CompanyRepository repository;

    public CompanyService(CompanyRepository repository) {
        this.repository = repository;
    }

    // Get company details
    public CompanyModel getCompany() {

        Company company = repository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalArgumentException("Company not found"));

        return convertToCompanyModel(company);
    }

    // Update company details
    public CompanyModel updateCompany(CompanyModel model) {

        Company company = repository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalArgumentException("Company not found"));

        company.setCompanyName(model.getCompanyName());
        company.setDepositAmount(model.getDepositeAmt());
        company.setProfitAmount(model.getProfitAmt());

        Company updated = repository.save(company);

        return convertToCompanyModel(updated);
    }

    // Entity to Model
    private CompanyModel convertToCompanyModel(Company company) {

        CompanyModel model = new CompanyModel();

        model.setId(company.getId());
        model.setCompanyName(company.getCompanyName());
        model.setDepositeAmt(company.getDepositAmount());
        model.setProfitAmt(company.getProfitAmount());

        return model;
    }
}