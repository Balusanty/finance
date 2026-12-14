package com.vmaq.finance.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vmaq.finance.Model.CompanyModel;
import com.vmaq.finance.service.CompanyService;

@RestController
@RequestMapping("/api/company")
public class CompanyController {

    private final CompanyService service;

    public CompanyController(CompanyService service) {
        this.service = service;
    }

    // Get company details
    @GetMapping
    public ResponseEntity<?> getCompany() {
        try {
            return ResponseEntity.ok(service.getCompany());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Update company details
    @PutMapping
    public ResponseEntity<?> updateCompany(@RequestBody CompanyModel model) {
        try {
            return ResponseEntity.ok(service.updateCompany(model));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
