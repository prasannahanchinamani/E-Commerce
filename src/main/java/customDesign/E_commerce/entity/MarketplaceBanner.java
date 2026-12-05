package customDesign.E_commerce.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="marketplace_banners")
public class MarketplaceBanner {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String imageUrl;
    private String link;
    private Instant startsAt;
    private Instant endsAt;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getTitle(){return title;} public void setTitle(String title){this.title=title;}
    public String getImageUrl(){return imageUrl;} public void setImageUrl(String imageUrl){this.imageUrl=imageUrl;}
    public String getLink(){return link;} public void setLink(String link){this.link=link;}
    public Instant getStartsAt(){return startsAt;} public void setStartsAt(Instant startsAt){this.startsAt=startsAt;}
    public Instant getEndsAt(){return endsAt;} public void setEndsAt(Instant endsAt){this.endsAt=endsAt;}
}

