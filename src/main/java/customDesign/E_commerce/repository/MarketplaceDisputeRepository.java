package customDesign.E_commerce.repository;

import customDesign.E_commerce.entity.MarketplaceDispute;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MarketplaceDisputeRepository extends JpaRepository<MarketplaceDispute, Long> {
    Page<MarketplaceDispute> findByOpenedBy(String openedBy, Pageable pageable);
    Page<MarketplaceDispute> findByStatus(String status, Pageable pageable);
    Page<MarketplaceDispute> findByOpenedByAndStatus(String openedBy, String status, Pageable pageable);
}

