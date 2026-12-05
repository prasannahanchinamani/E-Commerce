package customDesign.E_commerce.repository;

import customDesign.E_commerce.entity.MarketplaceReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MarketplaceReviewRepository extends JpaRepository<MarketplaceReview, Long> {
    Optional<MarketplaceReview> findByOrderId(Long orderId);
}

