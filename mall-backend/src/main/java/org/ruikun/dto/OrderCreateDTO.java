package org.ruikun.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class OrderCreateDTO {
    /**
     * 购物车ID列表（从购物车结算时使用）
     */
    private List<Long> cartIds;

    /**
     * 直接购买的商品列表（立即购买时使用）
     */
    @Valid
    private List<OrderItemDTO> products;

    @NotBlank(message = "收货人姓名不能为空")
    private String receiverName;

    @NotBlank(message = "收货人电话不能为空")
    private String receiverPhone;

    @NotBlank(message = "收货地址不能为空")
    private String receiverAddress;

    private String remark;

    /**
     * 使用的用户优惠券ID（可选）
     */
    private Long userCouponId;

    /**
     * 订单项DTO
     */
    @Data
    public static class OrderItemDTO {
        @NotNull(message = "商品ID不能为空")
        private Long productId;

        @NotNull(message = "数量不能为空")
        private Integer quantity;

        private String spec;
    }
}