package com.lauriel.store.repository;

import com.lauriel.store.entity.PromotionCampaign;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PromotionCampaignRepository extends JpaRepository<PromotionCampaign, Long> {
    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndCampaignIdNot(String code, Long campaignId);

    List<PromotionCampaign> findAllByOrderByCreatedDateDescCampaignIdDesc();
}
