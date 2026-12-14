package com.vmaq.finance.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vmaq.finance.Model.LoanMasterModel;
import com.vmaq.finance.entity.Company;
import com.vmaq.finance.entity.Customer;
import com.vmaq.finance.entity.LoanMaster;
import com.vmaq.finance.entity.LoanTransaction;
import com.vmaq.finance.repositories.CompanyRepository;
import com.vmaq.finance.repositories.LoanMasterRepository;

@Service
@Transactional
public class LoanMasterService {

    private final LoanMasterRepository loanMasterRepository;
    private final CompanyRepository companyRepository;
    private final LoanTransactionService loanTransactionService;

    public LoanMasterService(
            LoanMasterRepository loanMasterRepository,
            CompanyRepository companyRepository,
            LoanTransactionService loanTransactionService) {

        this.loanMasterRepository = loanMasterRepository;
        this.companyRepository = companyRepository;
        this.loanTransactionService = loanTransactionService;
    }

    // Get all loans
    public List<LoanMasterModel> getAllLoans() {
        return loanMasterRepository.findAll()
                .stream()
                .map(this::convertToModel)
                .toList();
    }

    // Get loan by ID
    public LoanMasterModel getLoanById(Integer id) {
        LoanMaster loan = loanMasterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Loan not found with ID: " + id));
        return convertToModel(loan);
    }

    // Add loan
    @Transactional
    public LoanMasterModel saveLoan(LoanMasterModel loanMaster) {
        if (loanMaster.getCustomerId() == null) {
            throw new IllegalArgumentException("Customer ID is required");
        }
        if (loanMaster.getInstallment() == null || loanMaster.getInstallment() <= 0) {
            throw new IllegalArgumentException("Installment must be greater than 0");
        }
        if (loanMaster.getInterestRate() == null) {
            throw new IllegalArgumentException("Interest rate is required");
        }

        LoanMaster loan = convertToEntity(loanMaster);
        loan.setCreatedDate(new Date());

        BigDecimal loanAmount = loan.getLoanAmount();
        if (loanAmount == null || loanAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid loan amount");
        }

        Company company = companyRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalArgumentException("Company not found"));

        if (company.getDepositAmount() == null) {
            throw new IllegalArgumentException("Company deposit is not configured");
        }
        if (company.getDepositAmount().compareTo(loanAmount) <= 0) {
            throw new IllegalArgumentException("Insufficient company deposit");
        }

        // Deduct loan amount from company deposit
        company.setDepositAmount(company.getDepositAmount().subtract(loanAmount));
        companyRepository.save(company);

        loan.setLoanTransactions(calculateIntstallments(loan));
        LoanMaster savedLoan = loanMasterRepository.save(loan);

        return convertToModel(savedLoan);
    }

    // Update loan
    public LoanMasterModel updateLoan(Integer id, LoanMasterModel updatedModel) {
        LoanMaster loan = loanMasterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Loan not found with ID: " + id));

        loan.setLoanAmount(updatedModel.getLoanAmount());
        loan.setInterestRate(updatedModel.getInterestRate());
        loan.setInstallment(updatedModel.getInstallment());
        loan.setLoanType(updatedModel.getLoanType());
        loan.setLoanNo(updatedModel.getLoanNo());
        loan.setPrincipalAmount(updatedModel.getPrincipalAmount());
        loan.setStatus(updatedModel.getStatus());
        loan.setCreatedBy(updatedModel.getCreatedBy());
        if (updatedModel.getCustomerId() != null) {
            Customer customer = new Customer();
            customer.setId(updatedModel.getCustomerId());
            loan.setCustomer(customer);
        }

        return convertToModel(loanMasterRepository.save(loan));
    }

    // Delete loan
    public void deleteLoan(Integer id) {
        if (!loanMasterRepository.existsById(id)) {
            throw new IllegalArgumentException("Loan not found with ID: " + id);
        }
        loanMasterRepository.deleteById(id);
    }

    // Pay an installment (kept for the older /api/loanmaster/duepayment route)
    public LoanTransaction duepayment(LoanTransaction loandue) {
        if (loandue == null || loandue.getId() == 0) {
            throw new IllegalArgumentException("Loan transaction ID is required");
        }
        return loanTransactionService.payInstallment(loandue.getId());
    }

    /**
     * Simple interest: interest = principal * rate * months / 1200,
     * each installment = (principal + interest) / months.
     */
    public List<LoanTransaction> calculateIntstallments(LoanMaster loan) {
        List<LoanTransaction> transactions = new ArrayList<>();

        BigDecimal principal = loan.getLoanAmount();
        BigDecimal rate = loan.getInterestRate();
        int count = loan.getInstallment();

        if (principal == null || rate == null || count <= 0) {
            throw new IllegalArgumentException(
                    "Loan amount, interest rate and installment are required");
        }

        BigDecimal months = BigDecimal.valueOf(count);
        BigDecimal thousandTwoHundred = BigDecimal.valueOf(1200);

        BigDecimal totalInterest = principal.multiply(rate).multiply(months)
                .divide(thousandTwoHundred, 2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = principal.add(totalInterest);
        BigDecimal installmentAmount = totalAmount.divide(months, 2, RoundingMode.HALF_UP);
        BigDecimal principalPerMonth = principal.divide(months, 2, RoundingMode.HALF_UP);
        BigDecimal interestPerMonth = totalInterest.divide(months, 2, RoundingMode.HALF_UP);

        LocalDate startDate = LocalDate.now();
        for (int i = 1; i <= count; i++) {
            LoanTransaction transaction = new LoanTransaction();
            transaction.setDueAmount(installmentAmount);
            transaction.setPrincipalAmount(principalPerMonth);
            transaction.setInterestAmount(interestPerMonth);
            transaction.setStatus("Pending");
            transaction.setDueDate(Date.from(startDate.plusMonths(i)
                    .atStartOfDay(ZoneId.systemDefault()).toInstant()));
            transaction.setLoanMaster(loan);
            transactions.add(transaction);
        }

        return transactions;
    }

    // Entity -> Model
    public LoanMasterModel convertToModel(LoanMaster loan) {
        LoanMasterModel model = new LoanMasterModel();

        model.setId(loan.getId());
        model.setLoanAmount(loan.getLoanAmount());
        model.setInterestRate(loan.getInterestRate());
        model.setInstallment(loan.getInstallment());
        model.setLoanType(loan.getLoanType());
        model.setCustomerId(loan.getCustomer() == null ? null : loan.getCustomer().getId());
        model.setLoanNo(loan.getLoanNo());
        model.setPrincipalAmount(loan.getPrincipalAmount());
        model.setStatus(loan.getStatus());
        model.setCreatedBy(loan.getCreatedBy());
        model.setCreatedDate(loan.getCreatedDate());

        if (loan.getId() != null) {
            model.setLoanTransactions(loanTransactionService.getByLoanId(loan.getId()));
        } else {
            model.setLoanTransactions(new ArrayList<>());
        }

        return model;
    }

    // Model -> Entity
    public LoanMaster convertToEntity(LoanMasterModel model) {
        LoanMaster loan = new LoanMaster();

        loan.setLoanAmount(model.getLoanAmount());
        loan.setInterestRate(model.getInterestRate());
        loan.setInstallment(model.getInstallment());
        loan.setLoanType(model.getLoanType());
        loan.setCreatedBy(model.getCreatedBy());
        loan.setLoanNo(model.getLoanNo());
        loan.setStatus(model.getStatus());
        loan.setPrincipalAmount(model.getPrincipalAmount() != null
                ? model.getPrincipalAmount() : model.getLoanAmount());

        if (model.getCustomerId() != null) {
            Customer customer = new Customer();
            customer.setId(model.getCustomerId());
            loan.setCustomer(customer);
        }

        return loan;
    }
}
