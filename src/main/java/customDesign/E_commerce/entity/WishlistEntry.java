package customDesign.E_commerce.entity;

import jakarta.persistence.*;

@Entity
@Table(name="wishlist_entries", uniqueConstraints=@UniqueConstraint(columnNames={"buyer_email","listing_id"}))
public class WishlistEntry {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="buyer_email", nullable=false)
    private String buyerEmail;
    @Column(name="listing_id", nullable=false)
    private Long listingId;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getBuyerEmail(){return buyerEmail;} public void setBuyerEmail(String buyerEmail){this.buyerEmail=buyerEmail;}
    public Long getListingId(){return listingId;} public void setListingId(Long listingId){this.listingId=listingId;}
}

