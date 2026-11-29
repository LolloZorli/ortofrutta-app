package it.tuonome.ortofrutta.product;

import it.tuonome.ortofrutta.company.CompanyScopedEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@SQLRestriction(CompanyScopedEntity.RESTRICTION)
public class Product extends CompanyScopedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 32)
    private String barcode;

    /** Riferimenti alle tipologiche di catalogo (chiavi esterne nel database). */
    @Column(nullable = false)
    private Long categoryId;

    @Column(nullable = false)
    private Long unitId;

    private Long originId;

    @Column(nullable = false)
    private Long vatRateId;

    private Long varietyId;
    private Long cultivationMethodId;
    private Long qualityGradeId;
    private Long packagingTypeId;
    private Long storageConditionId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal salePrice;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal minStock = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean active = true;

    protected Product() {
    }

    public Product(String name, Long categoryId, Long unitId, BigDecimal salePrice,
                   BigDecimal minStock, Long originId, Long vatRateId) {
        this(name, categoryId, unitId, salePrice, minStock, originId, vatRateId, null);
    }

    public Product(String name, Long categoryId, Long unitId, BigDecimal salePrice,
                   BigDecimal minStock, Long originId, Long vatRateId, String barcode) {
        this(name, categoryId, unitId, salePrice, minStock, originId, vatRateId, barcode,
                null, null, null, null, null);
    }

    public Product(String name, Long categoryId, Long unitId, BigDecimal salePrice,
                   BigDecimal minStock, Long originId, Long vatRateId, String barcode,
                   Long varietyId, Long cultivationMethodId, Long qualityGradeId,
                   Long packagingTypeId, Long storageConditionId) {
        update(name, categoryId, unitId, salePrice, minStock, originId, vatRateId, barcode,
                varietyId, cultivationMethodId, qualityGradeId, packagingTypeId, storageConditionId);
    }

    public void update(String name, Long categoryId, Long unitId, BigDecimal salePrice,
                       BigDecimal minStock, Long originId, Long vatRateId) {
        update(name, categoryId, unitId, salePrice, minStock, originId, vatRateId, null);
    }

    public void update(String name, Long categoryId, Long unitId, BigDecimal salePrice,
                       BigDecimal minStock, Long originId, Long vatRateId, String barcode) {
        update(name, categoryId, unitId, salePrice, minStock, originId, vatRateId, barcode,
                null, null, null, null, null);
    }

    public void update(String name, Long categoryId, Long unitId, BigDecimal salePrice,
                       BigDecimal minStock, Long originId, Long vatRateId, String barcode,
                       Long varietyId, Long cultivationMethodId, Long qualityGradeId,
                       Long packagingTypeId, Long storageConditionId) {
        this.name = name.trim();
        this.barcode = barcode == null || barcode.isBlank() ? null : barcode.trim();
        this.categoryId = categoryId;
        this.unitId = unitId;
        this.salePrice = salePrice;
        this.minStock = minStock == null ? BigDecimal.ZERO : minStock;
        this.originId = originId;
        this.vatRateId = vatRateId;
        this.varietyId = varietyId;
        this.cultivationMethodId = cultivationMethodId;
        this.qualityGradeId = qualityGradeId;
        this.packagingTypeId = packagingTypeId;
        this.storageConditionId = storageConditionId;
    }

    public void setActive(boolean active) { this.active = active; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getBarcode() { return barcode; }
    public Long getCategoryId() { return categoryId; }
    public Long getUnitId() { return unitId; }
    public Long getOriginId() { return originId; }
    public Long getVatRateId() { return vatRateId; }
    public Long getVarietyId() { return varietyId; }
    public Long getCultivationMethodId() { return cultivationMethodId; }
    public Long getQualityGradeId() { return qualityGradeId; }
    public Long getPackagingTypeId() { return packagingTypeId; }
    public Long getStorageConditionId() { return storageConditionId; }
    public BigDecimal getSalePrice() { return salePrice; }
    public BigDecimal getMinStock() { return minStock; }
    public boolean isActive() { return active; }
}
