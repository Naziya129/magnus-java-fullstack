
package com.magnus.magnus.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.magnus.magnus.entity.Employee;
import com.magnus.magnus.repository.EmployeeRepository;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // Add or update employee
    public Employee saveEmployee(Employee employee) {
        return employeeRepository.save(employee);
    }

    // Check duplicate email
    public boolean isEmailAlreadyExists(String email, Long id) {

        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        String cleanEmail = email.trim();

        if (id == null) {
            return employeeRepository.existsByEmailIgnoreCase(cleanEmail);
        }

        return employeeRepository.existsByEmailIgnoreCaseAndIdNot(
                cleanEmail, id);
    }

    // Check duplicate mobile number
    public boolean isMobileAlreadyExists(String mobileNumber, Long id) {

        if (mobileNumber == null || mobileNumber.trim().isEmpty()) {
            return false;
        }

        String cleanMobile = mobileNumber.trim();

        if (id == null) {
            return employeeRepository.existsByMobileNumber(cleanMobile);
        }

        return employeeRepository.existsByMobileNumberAndIdNot(
                cleanMobile, id);
    }

    // Get all employees
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    // Get employee by ID
    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id).orElse(null);
    }

    // Search employee by name
    public List<Employee> searchByName(String name) {

        return employeeRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                        name, name);
    }

    // Search employee by mobile number
    public List<Employee> searchByMobile(String mobileNumber) {
        return employeeRepository.findByMobileNumberContaining(mobileNumber);
    }

    // Delete employee
    public void deleteEmployee(Long id) {
        employeeRepository.deleteById(id);
    }
}
