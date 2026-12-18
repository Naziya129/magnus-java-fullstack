
package com.magnus.magnus.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.Valid;

import com.magnus.magnus.entity.Employee;
import com.magnus.magnus.service.EmployeeService;

@Controller
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // Display all employees
    @GetMapping("/employees")
    public String listEmployees(Model model) {

        List<Employee> employees = employeeService.getAllEmployees();

        model.addAttribute("employees", employees);
        model.addAttribute("searchName", "");
        model.addAttribute("searchMobile", "");

        return "employee-list";
    }

    // Show create employee form
    @GetMapping("/employees/create")
    public String showCreateForm(Model model) {

        model.addAttribute("employee", new Employee());

        return "employee-form";
    }

    // Save or update employee with validation
    @PostMapping("/employees/save")
    public String saveEmployee(
            @Valid @ModelAttribute("employee") Employee employee,
            BindingResult bindingResult) {

        // Stop if normal validation errors exist
        if (bindingResult.hasErrors()) {
            return "employee-form";
        }

        // Check duplicate email
        if (employeeService.isEmailAlreadyExists(
                employee.getEmail(), employee.getId())) {

            bindingResult.rejectValue(
                    "email",
                    "duplicate.email",
                    "This email is already registered."
            );
        }

        // Check duplicate mobile number
        if (employeeService.isMobileAlreadyExists(
                employee.getMobileNumber(), employee.getId())) {

            bindingResult.rejectValue(
                    "mobileNumber",
                    "duplicate.mobile",
                    "This mobile number is already registered."
            );
        }

        // Return form if duplicate errors exist
        if (bindingResult.hasErrors()) {
            return "employee-form";
        }

        // Save employee
        employeeService.saveEmployee(employee);

        return "redirect:/employees";
    }

    // Edit employee
    @GetMapping("/employees/edit/{id}")
    public String editEmployee(
            @PathVariable Long id,
            Model model) {

        Employee employee = employeeService.getEmployeeById(id);

        if (employee == null) {
            return "redirect:/employees";
        }

        model.addAttribute("employee", employee);

        return "employee-form";
    }

    // Search employee by name or mobile number
    @GetMapping("/employees/search")
    public String searchEmployees(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String mobileNumber,
            Model model) {

        List<Employee> employees;

        if (name != null && !name.trim().isEmpty()) {

            employees = employeeService.searchByName(name.trim());

        } else if (mobileNumber != null
                && !mobileNumber.trim().isEmpty()) {

            employees = employeeService.searchByMobile(
                    mobileNumber.trim()
            );

        } else {

            employees = employeeService.getAllEmployees();
        }

        model.addAttribute("employees", employees);
        model.addAttribute("searchName", name);
        model.addAttribute("searchMobile", mobileNumber);

        return "employee-list";
    }

    // Delete employee
    @GetMapping("/employees/delete/{id}")
    public String deleteEmployee(@PathVariable Long id) {

        employeeService.deleteEmployee(id);

        return "redirect:/employees";
    }
}
