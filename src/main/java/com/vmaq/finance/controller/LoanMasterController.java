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

import com.vmaq.finance.Model.LoanMasterModel;
import com.vmaq.finance.entity.LoanTransaction;
import com.vmaq.finance.service.LoanMasterService;

@RestController
@RequestMapping("/api/loanmaster")
public class LoanMasterController {

    private final LoanMasterService loanMasterService;

    public LoanMasterController(LoanMasterService loanMasterService) {
        this.loanMasterService = loanMasterService;
    }

    @GetMapping
    public ResponseEntity<List<LoanMasterModel>> getAllLoanMaster() {
        return ResponseEntity.ok(loanMasterService.getAllLoans());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getLoanMasterById(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(loanMasterService.getLoanById(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> saveLoan(@RequestBody LoanMasterModel loanMaster) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(loanMasterService.saveLoan(loanMaster));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateLoan(@PathVariable Integer id,
            @RequestBody LoanMasterModel loanMaster) {
        try {
            return ResponseEntity.ok(loanMasterService.updateLoan(id, loanMaster));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteLoan(@PathVariable Integer id) {
        try {
            loanMasterService.deleteLoan(id);
            return ResponseEntity.ok("Loan deleted successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Older installment-payment route (also available at
    // /api/loantransactions/pay/{id}).
    @PostMapping("/duepayment")
    public ResponseEntity<?> duepayment(@RequestBody LoanTransaction due) {
        try {
            return ResponseEntity.ok(loanMasterService.duepayment(due));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}
