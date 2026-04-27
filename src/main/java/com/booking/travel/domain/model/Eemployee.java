package com.booking.travel.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Eemployee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employee_id")
    private int id;

    @Column(name = "full_name", nullable = false,length = 100)
    @NotBlank(message = "Name cannot be blank")
    private String name;

    @Column(name = "age", nullable = false)
    @Min(value = 18, message = "Age must be at least 18")
    @Max(value = 65, message = "Age must be less than 65")
    private int age;

    @Column(name = "salary", nullable = false,
            precision = 10,    // total digits
            scale = 2          // digits after decimal → stores like 99999999.99
    )
    @DecimalMin(value = "0.0", inclusive = false, message = "Salary must be positive")
    private double salary;

    @Column(name = "email", nullable = false)
    private String email;

    @Enumerated(EnumType.STRING)   // Saves "ACTIVE"/"INACTIVE" string in DB (not 0/1)
    @Column(name = "status")
    private EmployeeStatus status;

    @Column(name = "created_at", updatable = false) // set once, never updated
    private LocalDateTime createdAt;

    // ─── Lifecycle Hooks ─────────────────────────────────────────
    @PrePersist  // Runs automatically BEFORE first INSERT
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.status = EmployeeStatus.ACTIVE;
    }

    @Override
    public String toString() {
        return "Employee{id=" + id + ", name='" + name + "', age=" + age + ", salary=" + salary + "}";
    }
}
