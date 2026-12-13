package com.example.project_web_real_estate.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/** Nhu cầu mua của khách hàng (chỉ khách có loại BUYER). */
@Getter
@Setter
@Entity
@Table(name = "customer_needs")
public class CustomerNeed extends SoftDeletable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "real_estate_type_id")
    private RealEstateType type;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(length = 100)
    private String district;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "direction_id")
    private Direction direction;

    @Column(name = "min_area", nullable = false, precision = 12, scale = 2)
    private BigDecimal minArea;

    @Column(name = "max_area", nullable = false, precision = 12, scale = 2)
    private BigDecimal maxArea;

    /** Ngân sách tối đa cho TỔNG giá bất động sản. */
    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal budget;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id")
    private NeedStatus status;

    @Column(length = 2000)
    private String note;

    public boolean hasStatus(String code) {
        return status != null && status.getCode().equals(code);
    }
}
