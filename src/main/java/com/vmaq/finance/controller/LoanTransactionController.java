package com.vmaq.finance.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vmaq.finance.Model.LoanTransactionModel;
import com.vmaq.finance.entity.LoanTransaction;
import com.vmaq.finance.service.LoanTransactionService;

@RestController
// Both spellings are kept so older Postman/UI requests keep working.
@RequestMapping({ "/api/loantransactions", "/api/loan-transactions" })
public class LoanTransactionController {

    private final LoanTransactionService loanTransactionService;

    public LoanTransactionController(
            LoanTransactionService loanTransactionService) {
        this.loanTransactionService = loanTransactionService;
    }

    // Get all loan transactions
    @GetMapping
    public ResponseEntity<List<LoanTransaction>> getAllTransactions() {
        return ResponseEntity.ok(loanTransactionService.getAllTransactions());
    }

    // Get transaction by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getTransactionById(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(loanTransactionService.getTransactionById(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Pay monthly installment
    @PutMapping("/pay/{id}")
    public ResponseEntity<?> payInstallment(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(loanTransactionService.payInstallment(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // Get all installments of one loan (flat DTO, no recursion)
    @GetMapping("/loan/{loanId}")
    public ResponseEntity<?> getByLoanId(@PathVariable Integer loanId) {
        try {
            return ResponseEntity.ok(loanTransactionService.getByLoanId(loanId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> addTransaction(
            @RequestBody LoanTransactionModel model) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(loanTransactionService.save(model));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTransaction(@PathVariable Integer id,
            @RequestBody LoanTransactionModel model) {
        try {
            return ResponseEntity.ok(loanTransactionService.update(id, model));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTransaction(@PathVariable Integer id) {
        try {
            loanTransactionService.delete(id);
            return ResponseEntity.ok("Loan transaction deleted successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
