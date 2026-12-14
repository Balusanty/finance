package com.vmaq.finance.service;

import java.util.ArrayList;
import java.util.List;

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

    public EmployeeService(EmployeeRepository repository,
                           CompanyRepository companyRepository) {
        this.repository = repository;
        this.companyRepository = companyRepository;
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

    // 3. Login by email – returns the company details the UI needs.
    public EmployeeModel login(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        Employee emp = repository.findByEmail(email.trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No employee found with email: " + email));

        EmployeeModel model = convertToEmployeeModel(emp);

        Company company = null;
        if (emp.getCompanyId() != null) {
            company = companyRepository.findById(emp.getCompanyId()).orElse(null);
        }
        if (company == null) {
            company = companyRepository.findFirstByOrderByIdAsc().orElse(null);
        }
        if (company != null) {
            model.setCompany(convertToCompanyModel(company));
        }

        return model;
    }

    // 4. Save employee (the employee table has no auto-increment column,
    // so a missing id is assigned as max(id) + 1 here).
    public EmployeeModel save(EmployeeModel model) {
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

        return convertToEmployeeModel(repository.save(emp));
    }

    // 5. Update employee
    public EmployeeModel update(Integer id, EmployeeModel model) {
        Employee emp = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee not found: " + id));

        emp.setEmployeeName(model.getName());
        emp.setAddress(model.getAddress());
        emp.setEmail(model.getEmail());
        emp.setPhoneNo(model.getPhoneNo());
        emp.setCompanyId(model.getCompanyId());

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

    private CompanyModel convertToCompanyModel(Company company) {
        CompanyModel model = new CompanyModel();
        model.setId(company.getId());
        model.setCompanyName(company.getCompanyName());
        model.setDepositeAmt(company.getDepositAmount());
        model.setProfitAmt(company.getProfitAmount());
        return model;
    }
}
