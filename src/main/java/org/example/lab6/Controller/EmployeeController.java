package org.example.lab6.Controller;

import jakarta.validation.Valid;
import org.example.lab6.ApiResponse.ApiResponse;
import org.example.lab6.Model.Employee;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/v1/employee")
public class EmployeeController {

    ArrayList<Employee> employees = new ArrayList<>();

    // 1. Get all employees
    @GetMapping("/get")
    public ResponseEntity<?> getEmployees() {
        return ResponseEntity.status(200).body(employees);
    }

    // 2. Add a new employee
    @PostMapping("/add")
    public ResponseEntity<?> addEmployee(@RequestBody @Valid Employee employee, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }
        employees.add(employee);
        return ResponseEntity.status(200).body(new ApiResponse("Employee added"));
    }

    // 3. Update an employee
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateEmployee(@PathVariable String id, @RequestBody @Valid Employee employee, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getId().equals(id)) {
                employees.set(i, employee);
                return ResponseEntity.status(200).body(new ApiResponse("Employee updated"));
            }
        }
        return ResponseEntity.status(404).body(new ApiResponse("Employee not found"));
    }

    // 4. Delete an employee
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable String id) {
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getId().equals(id)) {
                employees.remove(i);
                return ResponseEntity.status(200).body(new ApiResponse("Employee deleted"));
            }
        }
        return ResponseEntity.status(404).body(new ApiResponse("Employee not found"));
    }

    // 5. Search employees by position
    @GetMapping("/position/{position}")
    public ResponseEntity<?> getByPosition(@PathVariable String position) {
        if (!position.equals("supervisor") && !position.equals("coordinator")) {
            return ResponseEntity.status(400).body(new ApiResponse("Position must be supervisor or coordinator"));
        }
        ArrayList<Employee> result = new ArrayList<>();
        for (Employee e : employees) {
            if (e.getPosition().equals(position)) {
                result.add(e);
            }
        }
        return ResponseEntity.status(200).body(result);
    }

    // 6. Get employees by age range
    @GetMapping("/age-range/{minAge}/{maxAge}")
    public ResponseEntity<?> getByAgeRange(@PathVariable int minAge, @PathVariable int maxAge) {
        if (minAge < 0 || maxAge < 0 || minAge > maxAge) {
            return ResponseEntity.status(400).body(new ApiResponse("Invalid age range"));
        }
        ArrayList<Employee> result = new ArrayList<>();
        for (Employee e : employees) {
            if (e.getAge() >= minAge && e.getAge() <= maxAge) {
                result.add(e);
            }
        }
        return ResponseEntity.status(200).body(result);
    }

    // 7. Apply for annual leave
    @PutMapping("/apply-leave/{id}")
    public ResponseEntity<?> applyLeave(@PathVariable String id) {
        for (Employee e : employees) {
            if (e.getId().equals(id)) {
                if (e.isOnLeave()) {
                    return ResponseEntity.status(400).body(new ApiResponse("Employee is already on leave"));
                }
                if (e.getAnnualLeave() < 1) {
                    return ResponseEntity.status(400).body(new ApiResponse("Employee has no annual leave remaining"));
                }
                e.setOnLeave(true);
                e.setAnnualLeave(e.getAnnualLeave() - 1);
                return ResponseEntity.status(200).body(new ApiResponse("Annual leave approved"));
            }
        }
        return ResponseEntity.status(404).body(new ApiResponse("Employee not found"));
    }

    // 8. Get employees with no annual leave
    @GetMapping("/no-annual-leave")
    public ResponseEntity<?> getNoAnnualLeave() {
        ArrayList<Employee> result = new ArrayList<>();
        for (Employee e : employees) {
            if (e.getAnnualLeave() == 0) {
                result.add(e);
            }
        }
        return ResponseEntity.status(200).body(result);
    }

    // 9. Promote employee
    @PutMapping("/promote/{requesterId}/{employeeId}")
    public ResponseEntity<?> promoteEmployee(@PathVariable String requesterId, @PathVariable String employeeId) {
        Employee requester = null;
        Employee employee = null;

        for (Employee e : employees) {
            if (e.getId().equals(requesterId)) {
                requester = e;
            }
            if (e.getId().equals(employeeId)) {
                employee = e;
            }
        }

        if (requester == null) {
            return ResponseEntity.status(404).body(new ApiResponse("Requester not found"));
        }
        if (!requester.getPosition().equals("supervisor")) {
            return ResponseEntity.status(400).body(new ApiResponse("Only a supervisor can promote employees"));
        }
        if (employee == null) {
            return ResponseEntity.status(404).body(new ApiResponse("Employee not found"));
        }
        if (employee.getPosition().equals("supervisor")) {
            return ResponseEntity.status(400).body(new ApiResponse("Employee is already a supervisor"));
        }
        if (employee.getAge() < 30) {
            return ResponseEntity.status(400).body(new ApiResponse("Employee must be at least 30 years old"));
        }
        if (employee.isOnLeave()) {
            return ResponseEntity.status(400).body(new ApiResponse("Employee is currently on leave"));
        }

        employee.setPosition("supervisor");
        return ResponseEntity.status(200).body(new ApiResponse("Employee promoted to supervisor"));
    }
}