package com.example.project_web_real_estate.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Giao dịch. Không có xóa mềm: giao dịch là lịch sử và không bị xóa. */
@Getter
@Setter
@Entity
@Table(name = "transactions")
public class Transaction extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "real_estate_id")
    private RealEstate realEstate;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id")
    private Customer buyer;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id")
    private Customer seller;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_code")
    private Employee employee;

    /** Nhu cầu phát sinh giao dịch (có khi tạo từ gợi ý). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "need_id")
    private CustomerNeed need;

    @Column(name = "deal_value", nullable = false, precision = 18, scale = 2)
    private BigDecimal dealValue;

    /** Hoa hồng (tiền) của trung tâm. Khác với giá trị giao dịch. */
    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal commission = BigDecimal.ZERO;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id")
    private TransactionStatus status;

    @Column(length = 2000)
    private String note;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    public boolean hasStatus(String code) {
        return status != null && status.getCode().equals(code);
    }
}
