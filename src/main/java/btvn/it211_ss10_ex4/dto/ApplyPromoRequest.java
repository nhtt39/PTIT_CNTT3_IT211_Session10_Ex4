package btvn.it211_ss10_ex4.dto;

import lombok.Data;

@Data
public class ApplyPromoRequest {
    private Long orderId;
    private String promoCode;
}
