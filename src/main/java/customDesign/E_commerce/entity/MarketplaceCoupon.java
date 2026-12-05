package customDesign.E_commerce.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="marketplace_coupons")
public class MarketplaceCoupon {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, unique=true)
    private String code;
    private Integer percent;
    private LocalDate validTill;
    private Integer maxUses;
    private Integer used=0;
    private java.math.BigDecimal minOrder;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getCode(){return code;} public void setCode(String code){this.code=code;}
    public Integer getPercent(){return percent;} public void setPercent(Integer percent){this.percent=percent;}
    public LocalDate getValidTill(){return validTill;} public void setValidTill(LocalDate validTill){this.validTill=validTill;}
    public Integer getMaxUses(){return maxUses;} public void setMaxUses(Integer maxUses){this.maxUses=maxUses;}
    public Integer getUsed(){return used;} public void setUsed(Integer used){this.used=used;}
    public java.math.BigDecimal getMinOrder(){return minOrder;} public void setMinOrder(java.math.BigDecimal minOrder){this.minOrder=minOrder;}
}

