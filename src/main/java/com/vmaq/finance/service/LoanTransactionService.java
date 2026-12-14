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

import com.vmaq.finance.Model.LoanTransactionModel;
import com.vmaq.finance.entity.Company;
import com.vmaq.finance.entity.LoanMaster;
import com.vmaq.finance.entity.LoanTransaction;
import com.vmaq.finance.repositories.CompanyRepository;
import com.vmaq.finance.repositories.LoanMasterRepository;
import com.vmaq.finance.repositories.LoanTransactionRepository;

@Service
@Transactional
public class LoanTransactionService {

    private final LoanTransactionRepository repository;
    private final LoanMasterRepository loanMasterRepository;
    private final CompanyRepository companyRepository;

    public LoanTransactionService(LoanTransactionRepository repository,
                                  LoanMasterRepository loanMasterRepository,
                                  CompanyRepository companyRepository) {
        this.repository = repository;
        this.loanMasterRepository = loanMasterRepository;
        this.companyRepository = companyRepository;
    }

    // ------------------------------------------------------------------
    // DTO API (safe for JSON; no back-reference to LoanMaster)
    // ------------------------------------------------------------------

    public List<LoanTransactionModel> getAll() {
        List<LoanTransactionModel> result = new ArrayList<>();
        for (LoanTransaction transaction : repository.findAll()) {
            result.add(toModel(transaction));
        }
        return result;
    }

    public List<LoanTransactionModel> getByLoanId(Integer loanId) {
        if (loanId == null) {
            throw new IllegalArgumentException("loanId is required");
        }
        List<LoanTransactionModel> result = new ArrayList<>();
        for (LoanTransaction transaction : repository.findByLoanMasterId(loanId)) {
            result.add(toModel(transaction));
        }
        return result;
    }

    public LoanTransactionModel getById(Integer id) {
        return toModel(findEntity(id));
    }

    public LoanTransactionModel save(LoanTransactionModel model) {
        LoanTransaction transaction = new LoanTransaction();
        apply(model, transaction);
        return toModel(repository.save(transaction));
    }

    public LoanTransactionModel update(Integer id, LoanTransactionModel model) {
        LoanTransaction transaction = findEntity(id);
        apply(model, transaction);
        return toModel(repository.save(transaction));
    }

    public void delete(Integer id) {
        repository.delete(findEntity(id));
    }

    // ------------------------------------------------------------------
    // Entity API used by the existing /api/loantransactions endpoints
    // ------------------------------------------------------------------

    public List<LoanTransaction> getAllTransactions() {
        return repository.findAll();
    }

    public LoanTransaction getTransactionById(Integer id) {
        return findEntity(id);
    }

    /**
     * Pay one installment: mark it PAID, credit the company deposit with the
     * due amount and credit the interest portion to the company profit.
     *
     * Older installment rows were saved without principal/interest values, so
     * those amounts are derived from the parent loan when missing.
     */
    public LoanTransaction payInstallment(Integer id) {
        LoanTransaction transaction = findEntity(id);

        if ("PAID".equalsIgnoreCase(transaction.getStatus())) {
            return transaction;
        }

        BigDecimal dueAmount = transaction.getDueAmount() == null
                ? BigDecimal.ZERO : transaction.getDueAmount();
        BigDecimal interest = resolveInterest(transaction);
        BigDecimal principal = resolvePrincipal(transaction);

        transaction.setStatus("PAID");
        transaction.setPaidAmount(dueAmount);
        transaction.setPaidDate(new Date());

        if (interest.signum() > 0
                && (transaction.getInterestAmount() == null
                        || transaction.getInterestAmount().signum() == 0)) {
            transaction.setInterestAmount(interest);
        }

        if (principal != null && principal.signum() > 0
                && (transaction.getPrincipalAmount() == null
                        || transaction.getPrincipalAmount().signum() == 0)) {
            transaction.setPrincipalAmount(principal);
        }

        repository.save(transaction);

        Company company = companyRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Company not found"));
        BigDecimal deposit = company.getDepositAmount() == null
                ? BigDecimal.ZERO : company.getDepositAmount();
        company.setDepositAmount(deposit.add(dueAmount));

        BigDecimal profit = company.getProfitAmount() == null
                ? BigDecimal.ZERO : company.getProfitAmount();
        company.setProfitAmount(profit.add(interest));

        companyRepository.save(company);

        return transaction;
    }

    /**
     * Interest already stored on the installment, or the interest embedded in
     * the installment amount for legacy rows. Deriving it from
     * {@code dueAmount - principal} keeps the credited profit equal to what
     * the customer actually paid, even for old rows created with a different
     * interest convention.
     */
    private BigDecimal resolveInterest(LoanTransaction transaction) {
        BigDecimal storedInterest = transaction.getInterestAmount();

        if (storedInterest != null && storedInterest.signum() > 0) {
            return storedInterest;
        }

        BigDecimal dueAmount = transaction.getDueAmount();
        BigDecimal principal = resolvePrincipal(transaction);

        if (dueAmount != null && principal != null
                && dueAmount.compareTo(principal) > 0) {
            return dueAmount.subtract(principal)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        LoanMaster loan = transaction.getLoanMaster();
        if (loan == null || loan.getLoanAmount() == null
                || loan.getInterestRate() == null
                || loan.getInstallment() == null
                || loan.getInstallment() <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal months = BigDecimal.valueOf(loan.getInstallment());
        BigDecimal totalInterest = loan.getLoanAmount()
                .multiply(loan.getInterestRate())
                .multiply(months)
                .divide(BigDecimal.valueOf(1200), 2, RoundingMode.HALF_UP);

        return totalInterest.divide(months, 2, RoundingMode.HALF_UP);
    }

    /**
     * Principal already stored on the installment, or the monthly principal
     * derived from the loan amount for legacy rows.
     */
    private BigDecimal resolvePrincipal(LoanTransaction transaction) {
        BigDecimal storedPrincipal = transaction.getPrincipalAmount();

        if (storedPrincipal != null && storedPrincipal.signum() > 0) {
            return storedPrincipal;
        }

        LoanMaster loan = transaction.getLoanMaster();
        if (loan == null || loan.getLoanAmount() == null
                || loan.getInstallment() == null
                || loan.getInstallment() <= 0) {
            return null;
        }

        return loan.getLoanAmount().divide(
                BigDecimal.valueOf(loan.getInstallment()),
                2,
                RoundingMode.HALF_UP);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private LoanTransaction findEntity(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Loan transaction not found: " + id));
    }

    private void apply(LoanTransactionModel model, LoanTransaction transaction) {
        if (model.getLoanId() == null) {
            throw new IllegalArgumentException("loanId is required");
        }

        LoanMaster loan = loanMasterRepository.findById(model.getLoanId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Loan not found with ID: " + model.getLoanId()));

        transaction.setLoanMaster(loan);
        transaction.setDueAmount(model.getDueAmount());
        transaction.setStatus(model.getStatus());
        transaction.setPrincipalAmount(model.getPrincipalAmount());
        transaction.setInterestAmount(model.getInterestAmount());
        transaction.setPaidAmount(model.getPaidAmount());
        transaction.setPaidDate(model.getPaidDate());

        LocalDate dueDate = model.getDueDate();
        transaction.setDueDate(dueDate == null ? null : Date.from(dueDate
                .atStartOfDay(ZoneId.systemDefault()).toInstant()));
    }

    private LoanTransactionModel toModel(LoanTransaction transaction) {
        LoanTransactionModel model = new LoanTransactionModel();
        model.setId(transaction.getId());
        model.setDueAmount(transaction.getDueAmount());
        model.setStatus(transaction.getStatus());
        model.setPrincipalAmount(transaction.getPrincipalAmount());
        model.setInterestAmount(transaction.getInterestAmount());
        model.setPaidAmount(transaction.getPaidAmount());
        model.setPaidDate(transaction.getPaidDate());

        Date dueDate = transaction.getDueDate();
        if (dueDate != null) {
            // @Temporal(DATE) returns java.sql.Date, whose toInstant() throws
            // UnsupportedOperationException. Copy the millis into a util.Date first.
            LocalDate localDate = dueDate instanceof java.sql.Date sqlDate
                    ? sqlDate.toLocalDate()
                    : new java.util.Date(dueDate.getTime()).toInstant()
                            .atZone(ZoneId.systemDefault()).toLocalDate();
            model.setDueDate(localDate);
        }
        if (transaction.getLoanMaster() != null) {
            model.setLoanId(transaction.getLoanMaster().getId());
        }
        return model;
    }
}
