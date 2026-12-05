package customDesign.E_commerce.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="marketplace_reviews")
public class MarketplaceReview {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="order_id", nullable=false, unique=true)
    private Long orderId;
    @Column(nullable=false)
    private Integer rating;
    @Column(length=2000)
    private String comment;
    @Column(name="author_email", nullable=false)
    private String authorEmail;
    @Column(nullable=false)
    private Instant createdAt;
    @Column(length=2000)
    private String sellerReply;
    private Instant repliedAt;

    @PrePersist void onCreate(){createdAt=Instant.now();}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getOrderId(){return orderId;} public void setOrderId(Long orderId){this.orderId=orderId;}
    public Integer getRating(){return rating;} public void setRating(Integer rating){this.rating=rating;}
    public String getComment(){return comment;} public void setComment(String comment){this.comment=comment;}
    public String getAuthorEmail(){return authorEmail;} public void setAuthorEmail(String authorEmail){this.authorEmail=authorEmail;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant createdAt){this.createdAt=createdAt;}
    public String getSellerReply(){return sellerReply;} public void setSellerReply(String sellerReply){this.sellerReply=sellerReply;}
    public Instant getRepliedAt(){return repliedAt;} public void setRepliedAt(Instant repliedAt){this.repliedAt=repliedAt;}
}

