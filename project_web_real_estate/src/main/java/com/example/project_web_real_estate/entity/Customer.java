package com.example.project_web_real_estate.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "customers")
public class Customer extends SoftDeletable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(length = 150)
    private String email;

    @Column(length = 255)
    private String address;

    @Column(name = "id_number", length = 20)
    private String idNumber;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gender_id")
    private Gender gender;

    @Column(length = 2000)
    private String note;

    /** Một khách hàng có thể đồng thời là BUYER và SELLER (bảng liên kết customer_type_assignments). */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "customer_type_assignments",
            joinColumns = @JoinColumn(name = "customer_id"),
            inverseJoinColumns = @JoinColumn(name = "customer_type_id"))
    private Set<CustomerType> types = new HashSet<>();

    public boolean hasType(String code) {
        return types.stream().anyMatch(t -> t.getCode().equals(code));
    }
}
