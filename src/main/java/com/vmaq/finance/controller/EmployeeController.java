
package com.vmaq.finance.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.vmaq.finance.Model.EmployeeModel;
import com.vmaq.finance.service.EmployeeService;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // GET all employees
    @GetMapping
    public ResponseEntity<List<EmployeeModel>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAll());
    }

    // GET employee by ID
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeModel> getEmployeeById(
            @PathVariable Integer id) {
        return ResponseEntity.ok(employeeService.getById(id));
    }

    // POST: Login using email and password
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        try {
            String email = body == null ? null : body.get("email");
            String password = body == null ? null : body.get("password");

            return ResponseEntity.ok(
                    employeeService.login(email, password));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());
        }
    }

    // POST: Add employee
    @PostMapping
    public ResponseEntity<?> addEmployee(@RequestBody EmployeeModel model) {
        try {
            EmployeeModel saved = employeeService.save(model);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // PUT: Update employee
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeModel> updateEmployee(
            @PathVariable Integer id,
            @RequestBody EmployeeModel model) {
        return ResponseEntity.ok(employeeService.update(id, model));
    }

    // DELETE employee
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEmployee(@PathVariable Integer id) {
        return ResponseEntity.ok(employeeService.delete(id));
    }
}
