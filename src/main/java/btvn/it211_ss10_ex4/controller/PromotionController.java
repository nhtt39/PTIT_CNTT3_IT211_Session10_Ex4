package btvn.it211_ss10_ex4.controller;

import btvn.it211_ss10_ex4.dto.*;
import btvn.it211_ss10_ex4.entity.Order;
import btvn.it211_ss10_ex4.repository.OrderRepository;
import btvn.it211_ss10_ex4.service.PromotionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/promo")
public class PromotionController {

    @Autowired private PromotionService promoService;
    @Autowired private OrderRepository orderRepository;

    // Hỗ trợ tạo đơn hàng mẫu để test
    @PostMapping("/create-mock-order")
    public ResponseEntity<Order> createMockOrder() {
        Order o = new Order();
        o.setTotalAmount(1000000.0); // 1 triệu
        return ResponseEntity.ok(orderRepository.save(o));
    }

    @PostMapping
    public ResponseEntity<?> createPromo(@Valid @RequestBody PromotionRequest req) {
        return ResponseEntity.ok(promoService.createPromotion(req));
    }

    @PostMapping("/apply")
    public ResponseEntity<?> applyPromo(@RequestBody ApplyPromoRequest req) {
        return ResponseEntity.ok(promoService.applyPromo(req));
    }
}