package customDesign.E_commerce.repository;

import customDesign.E_commerce.entity.WishlistEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WishlistEntryRepository extends JpaRepository<WishlistEntry, Long> {
    List<WishlistEntry> findByBuyerEmail(String buyerEmail);
    Optional<WishlistEntry> findByBuyerEmailAndListingId(String buyerEmail, Long listingId);
    void deleteByBuyerEmailAndListingId(String buyerEmail, Long listingId);
}

