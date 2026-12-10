package com.lauriel.store.service;

import com.lauriel.store.entity.PromotionCampaign;
import com.lauriel.store.entity.enums.ActiveStatus;
import com.lauriel.store.exception.BadRequestException;
import com.lauriel.store.exception.ResourceNotFoundException;
import com.lauriel.store.repository.OrderPromotionRepository;
import com.lauriel.store.repository.PromotionCampaignRepository;
import com.lauriel.store.repository.PromotionRepository;
import com.lauriel.store.repository.VoucherRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PromotionCampaignService {

    private final PromotionCampaignRepository campaigns;
    private final PromotionRepository promotions;
    private final VoucherRepository vouchers;
    private final OrderPromotionRepository orderPromotions;

    public PromotionCampaignService(
        PromotionCampaignRepository campaigns,
        PromotionRepository promotions,
        VoucherRepository vouchers,
        OrderPromotionRepository orderPromotions
    ) {
        this.campaigns = campaigns;
        this.promotions = promotions;
        this.vouchers = vouchers;
        this.orderPromotions = orderPromotions;
    }

    @Transactional(readOnly = true)
    public List<PromotionCampaign> listAll() {
        return campaigns.findAllByOrderByCreatedDateDescCampaignIdDesc();
    }

    @Transactional(readOnly = true)
    public PromotionCampaign detail(Long id) {
        return campaigns.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chương trình khuyến mãi"));
    }

    @Transactional(readOnly = true)
    public PromotionCampaign findOptional(Long id) {
        return id == null ? null : campaigns.findById(id).orElse(null);
    }

    @Transactional
    public PromotionCampaign save(
        Long campaignId,
        String code,
        String name,
        LocalDateTime createdDate,
        LocalDateTime endDate,
        ActiveStatus status
    ) {
        String normName = name == null ? "" : name.strip();
        if (normName.isEmpty() || normName.length() > 200) {
            throw new BadRequestException("Tên chương trình không hợp lệ (1-200 ký tự)");
        }
        if (createdDate == null || endDate == null || !createdDate.isBefore(endDate)) {
            throw new BadRequestException("Ngày tạo phải trước ngày kết thúc");
        }
        ActiveStatus safeStatus = status != null ? status : ActiveStatus.ACTIVE;

        PromotionCampaign entity;
        String normCode = code == null ? "" : code.strip().toUpperCase(Locale.ROOT);
        if (campaignId == null) {
            if (normCode.isEmpty()) {
                normCode = generateUniqueCode(createdDate);
            } else if (normCode.length() > 50) {
                throw new BadRequestException("Mã chương trình không hợp lệ (1-50 ký tự)");
            } else if (campaigns.existsByCodeIgnoreCase(normCode)) {
                throw new BadRequestException("Mã chương trình khuyến mãi đã tồn tại");
            }
            entity = new PromotionCampaign();
        } else {
            entity = detail(campaignId);
            if (normCode.isEmpty()) {
                normCode = entity.getCode();
            } else if (normCode.length() > 50) {
                throw new BadRequestException("Mã chương trình không hợp lệ (1-50 ký tự)");
            } else if (campaigns.existsByCodeIgnoreCaseAndCampaignIdNot(normCode, campaignId)) {
                throw new BadRequestException("Mã chương trình khuyến mãi đã tồn tại");
            }
        }

        entity.setCode(normCode);
        entity.setName(normName);
        entity.setCreatedDate(createdDate);
        entity.setEndDate(endDate);
        entity.setStatus(safeStatus);
        return campaigns.save(entity);
    }

    private String generateUniqueCode(LocalDateTime date) {
        String prefix = "CTKM-" + java.time.format.DateTimeFormatter.ofPattern("yyMMdd").format(date) + "-";
        int seq = 1;
        String candidate;
        do {
            candidate = prefix + String.format("%03d", seq++);
        } while (campaigns.existsByCodeIgnoreCase(candidate));
        return candidate;
    }

    @Transactional
    public void delete(Long id) {
        PromotionCampaign entity = detail(id);
        promotions.clearCampaign(id);
        vouchers.clearCampaign(id);
        orderPromotions.clearCampaign(id);
        campaigns.delete(entity);
    }

    @Transactional(readOnly = true)
    public Long getPromotionCampaignId(Long promotionId) {
        return promotions.findById(promotionId)
            .map(p -> p.getCampaign() != null ? p.getCampaign().getCampaignId() : null)
            .orElse(null);
    }

    @Transactional(readOnly = true)
    public Long getVoucherCampaignId(Long voucherId) {
        return vouchers.findById(voucherId)
            .map(v -> v.getCampaign() != null ? v.getCampaign().getCampaignId() : null)
            .orElse(null);
    }

    @Transactional(readOnly = true)
    public Long getOrderPromotionCampaignId(Long orderPromotionId) {
        return orderPromotions.findById(orderPromotionId)
            .map(op -> op.getCampaign() != null ? op.getCampaign().getCampaignId() : null)
            .orElse(null);
    }

    @Transactional
    public void assignToPromotion(Long promotionId, Long campaignId) {
        var promo = promotions.findById(promotionId)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khuyến mãi"));
        promo.setCampaign(campaignId != null ? detail(campaignId) : null);
    }

    @Transactional
    public void assignToVoucher(Long voucherId, Long campaignId) {
        var voucher = vouchers.findById(voucherId)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mã giảm giá"));
        voucher.setCampaign(campaignId != null ? detail(campaignId) : null);
    }

    @Transactional
    public void assignToOrderPromotion(Long orderPromotionId, Long campaignId) {
        var op = orderPromotions.findById(orderPromotionId)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khuyến mãi đơn hàng"));
        op.setCampaign(campaignId != null ? detail(campaignId) : null);
    }
}
