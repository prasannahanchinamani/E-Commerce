package customDesign.E_commerce.repository;

import customDesign.E_commerce.entity.MarketplaceCoupon;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MarketplaceCouponRepository extends JpaRepository<MarketplaceCoupon, Long> {
    Optional<MarketplaceCoupon> findByCodeIgnoreCase(String code);
}

