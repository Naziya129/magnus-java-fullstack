
package com.magnus.magnus.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.magnus.magnus.entity.Employee;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // Check whether email already exists
    boolean existsByEmailIgnoreCase(String email);

    // Check duplicate email excluding current employee during update
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    // Check whether mobile number already exists
    boolean existsByMobileNumber(String mobileNumber);

    // Check duplicate mobile excluding current employee during update
    boolean existsByMobileNumberAndIdNot(String mobileNumber, Long id);

    // Search employee by first name or last name
    List<Employee> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String firstName, String lastName);

    // Search employee by mobile number
    List<Employee> findByMobileNumberContaining(String mobileNumber);
}
