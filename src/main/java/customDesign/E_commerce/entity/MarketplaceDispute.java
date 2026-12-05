package customDesign.E_commerce.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="marketplace_disputes")
public class MarketplaceDispute {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="order_id", nullable=false)
    private Long orderId;
    @Column(length=2000, nullable=false)
    private String reason;
    @Column(nullable=false)
    private String status="OPEN";
    @Column(name="opened_by", nullable=false)
    private String openedBy;
    @Column(nullable=false)
    private Instant openedAt;
    private String resolution;

    @PrePersist void onCreate(){openedAt=Instant.now();}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getOrderId(){return orderId;} public void setOrderId(Long orderId){this.orderId=orderId;}
    public String getReason(){return reason;} public void setReason(String reason){this.reason=reason;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public String getOpenedBy(){return openedBy;} public void setOpenedBy(String openedBy){this.openedBy=openedBy;}
    public Instant getOpenedAt(){return openedAt;} public void setOpenedAt(Instant openedAt){this.openedAt=openedAt;}
    public String getResolution(){return resolution;} public void setResolution(String resolution){this.resolution=resolution;}
}

