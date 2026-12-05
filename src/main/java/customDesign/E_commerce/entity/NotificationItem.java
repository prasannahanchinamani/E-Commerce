package customDesign.E_commerce.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="notification_items")
public class NotificationItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="recipient_email", nullable=false)
    private String recipientEmail;
    private String type;
    private String title;
    @Column(nullable=false)
    private boolean readFlag=false;
    @Column(nullable=false)
    private Instant createdAt;

    @PrePersist void onCreate(){createdAt=Instant.now();}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getRecipientEmail(){return recipientEmail;} public void setRecipientEmail(String recipientEmail){this.recipientEmail=recipientEmail;}
    public String getType(){return type;} public void setType(String type){this.type=type;}
    public String getTitle(){return title;} public void setTitle(String title){this.title=title;}
    public boolean isRead(){return readFlag;} public void setRead(boolean read){this.readFlag=read;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant createdAt){this.createdAt=createdAt;}
}

