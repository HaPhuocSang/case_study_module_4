package com.example.project_web_real_estate.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
@Setter
@Entity
@Table(name = "real_estates")
public class RealEstate extends SoftDeletable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "real_estate_type_id")
    private RealEstateType type;

    /** Khách hàng bán = chủ sở hữu, phải có loại SELLER. */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id")
    private Customer seller;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String district;

    @Column(length = 100)
    private String ward;

    @Column(name = "address_detail", nullable = false, length = 255)
    private String addressDetail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "direction_id")
    private Direction direction;

    /** Diện tích (m2). */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal area;

    /** Giá kỳ vọng trên mỗi m2. */
    @Column(name = "unit_price", nullable = false, precision = 18, scale = 2)
    private BigDecimal unitPrice;

    @Column(length = 2000)
    private String note;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id")
    private RealEstateStatus status;

    @OneToMany(mappedBy = "realEstate")
    private List<RealEstateImage> images = new ArrayList<>();

    /** Tổng giá = giá kỳ vọng x diện tích.*/
    public BigDecimal getTotalPrice() {
        if (area == null || unitPrice == null) return null;
        return unitPrice.multiply(area);
    }

    public String getFullAddress() {
        return Stream.of(addressDetail, ward, district, city)
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(", "));
    }


    public List<RealEstateImage> getSortedImages() {
        return images.stream()
                .sorted(Comparator.comparing(RealEstateImage::isPrimaryImage).reversed()
                        .thenComparing(RealEstateImage::getSortOrder)
                        .thenComparing(RealEstateImage::getId))
                .toList();
    }

    public Optional<RealEstateImage> getPrimaryImage() {
        return getSortedImages().stream().filter(RealEstateImage::isPrimaryImage).findFirst();
    }

    public boolean hasStatus(String code) {
        return status != null && status.getCode().equals(code);
    }
}
