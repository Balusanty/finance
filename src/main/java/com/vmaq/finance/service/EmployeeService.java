
package com.vmaq.finance.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.vmaq.finance.Model.CompanyModel;
import com.vmaq.finance.Model.EmployeeModel;
import com.vmaq.finance.entity.Company;
import com.vmaq.finance.entity.Employee;
import com.vmaq.finance.repositories.CompanyRepository;
import com.vmaq.finance.repositories.EmployeeRepository;

@Service
public class EmployeeService {

    private final EmployeeRepository repository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeService(EmployeeRepository repository,
                           CompanyRepository companyRepository,
                           PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.companyRepository = companyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 1. Get all employees
    public List<EmployeeModel> getAll() {
        List<EmployeeModel> result = new ArrayList<>();

        for (Employee emp : repository.findAll()) {
            result.add(convertToEmployeeModel(emp));
        }

        return result;
    }

    // 2. Get employee by ID
    public EmployeeModel getById(Integer id) {
        Employee emp = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee not found: " + id));

        return convertToEmployeeModel(emp);
    }

    // 3. Login using email and password
    public EmployeeModel login(String email, String password) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        Employee emp = repository.findByEmail(email.trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid email or password"));

        if (emp.getPassword() == null ||
                !passwordEncoder.matches(password, emp.getPassword())) {
            throw new IllegalArgumentException(
                    "Invalid email or password");
        }

        EmployeeModel model = convertToEmployeeModel(emp);

        Company company = null;

        if (emp.getCompanyId() != null) {
            company = companyRepository.findById(emp.getCompanyId())
                    .orElse(null);
        }

        if (company == null) {
            company = companyRepository.findFirstByOrderByIdAsc()
                    .orElse(null);
        }

        if (company != null) {
            model.setCompany(convertToCompanyModel(company));
        }

        return model;
    }

    // 4. Save employee
    public EmployeeModel save(EmployeeModel model) {

        if (model.getPassword() == null ||
                model.getPassword().isBlank()) {
            throw new IllegalArgumentException(
                    "Password is required for a new employee");
        }

        Employee emp = convertToEmployee(model);

        if (emp.getId() == null) {
            int nextId = repository.findTopByOrderByIdDesc()
                    .map(e -> e.getId() == null ? 1 : e.getId() + 1)
                    .orElse(1);

            emp.setId(nextId);

        } else if (repository.existsById(emp.getId())) {
            throw new IllegalArgumentException(
                    "Employee ID already exists: " + emp.getId());
        }

        // Hash password before saving
        emp.setPassword(passwordEncoder.encode(model.getPassword()));

        return convertToEmployeeModel(repository.save(emp));
    }

    // 5. Update employee
    public EmployeeModel update(Integer id, EmployeeModel model) {

        Employee emp = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee not found: " + id));

        emp.setEmployeeName(model.getName() != null
                ? model.getName() : model.getEmployeeName());

        emp.setAddress(model.getAddress());
        emp.setEmail(model.getEmail());
        emp.setPhoneNo(model.getPhoneNo());
        emp.setCompanyId(model.getCompanyId());

        // Update password only when a new password is provided
        if (model.getPassword() != null &&
                !model.getPassword().isBlank()) {

            emp.setPassword(
                    passwordEncoder.encode(model.getPassword()));
        }

        return convertToEmployeeModel(repository.save(emp));
    }

    // 6. Delete employee
    public String delete(Integer id) {

        Employee emp = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee not found: " + id));

        repository.delete(emp);

        return "Employee deleted successfully";
    }

    // Convert Entity to Model
    public EmployeeModel convertToEmployeeModel(Employee emp) {

        EmployeeModel model = new EmployeeModel();

        model.setId(emp.getId());
        model.setName(emp.getEmployeeName());
        model.setAddress(emp.getAddress());
        model.setEmail(emp.getEmail());
        model.setPhoneNo(emp.getPhoneNo());
        model.setCompanyId(emp.getCompanyId());

        return model;
    }

    // Convert Model to Entity
    public Employee convertToEmployee(EmployeeModel model) {

        Employee emp = new Employee();

        emp.setId(model.getId());

        emp.setEmployeeName(model.getName() != null
                ? model.getName() : model.getEmployeeName());

        emp.setAddress(model.getAddress());
        emp.setEmail(model.getEmail());
        emp.setPhoneNo(model.getPhoneNo());
        emp.setCompanyId(model.getCompanyId());

        return emp;
    }

    // Convert Company Entity to Company Model
    private CompanyModel convertToCompanyModel(Company company) {

        CompanyModel model = new CompanyModel();

        model.setId(company.getId());
        model.setCompanyName(company.getCompanyName());
        model.setDepositeAmt(company.getDepositAmount());
        model.setProfitAmt(company.getProfitAmount());

        return model;
    }
}
