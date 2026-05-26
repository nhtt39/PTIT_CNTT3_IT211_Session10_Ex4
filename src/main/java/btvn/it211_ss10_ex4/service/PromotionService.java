package btvn.it211_ss10_ex4.service;

import btvn.it211_ss10_ex4.dto.*;
import btvn.it211_ss10_ex4.entity.*;
import btvn.it211_ss10_ex4.exception.BusinessException;
import btvn.it211_ss10_ex4.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PromotionService {

    @Autowired private PromotionRepository promoRepository;
    @Autowired private OrderRepository orderRepository;

    public Promotion createPromotion(PromotionRequest req) {
        log.info("Tạo mới chương trình khuyến mãi: {} - Giảm {}%", req.getCode(), req.getDiscountPercent());
        Promotion p = new Promotion();
        p.setCode(req.getCode());
        p.setDiscountPercent(req.getDiscountPercent());
        p.setIsActive(req.getIsActive() != null ? req.getIsActive() : true);
        return promoRepository.save(p);
    }

    public Order applyPromo(ApplyPromoRequest req) {
        log.info("Nhận yêu cầu áp dụng mã {} cho Order ID: {}", req.getPromoCode(), req.getOrderId());

        // 1. Xử lý Bẫy dữ liệu (Giả lập lỗi)
        if ("EXPIRED".equalsIgnoreCase(req.getPromoCode())) {
            throw new BusinessException("PROMO_EXPIRED", "Mã khuyến mãi đã hết hạn sử dụng.");
        }
        if ("CRASH".equalsIgnoreCase(req.getPromoCode())) {
            // Giả lập một lỗi hệ thống tồi tệ (NullPointerException)
            String nullStr = null;
            nullStr.length();
        }

        // 2. Logic nghiệp vụ bình thường
        Order order = orderRepository.findById(req.getOrderId())
                .orElseThrow(() -> new BusinessException("ORDER_NOT_FOUND", "Không tìm thấy đơn hàng."));

        Promotion promo = promoRepository.findByCode(req.getPromoCode())
                .orElseThrow(() -> new BusinessException("PROMO_NOT_FOUND", "Mã khuyến mãi không tồn tại."));

        if (!promo.getIsActive()) {
            throw new BusinessException("PROMO_DISABLED", "Mã khuyến mãi đã bị vô hiệu hóa.");
        }

        // 3. Tính toán tiền
        double discountAmount = order.getTotalAmount() * (promo.getDiscountPercent() / 100.0);
        double finalAmount = order.getTotalAmount() - discountAmount;

        order.setDiscountAmount(discountAmount);
        order.setFinalAmount(finalAmount);

        log.info("Áp dụng mã thành công. Đơn hàng {}: Tổng {} -> Giảm {} -> Còn {}",
                order.getId(), order.getTotalAmount(), discountAmount, finalAmount);

        return orderRepository.save(order);
    }
}