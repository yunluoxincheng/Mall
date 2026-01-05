package org.ruikun.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 积分兑换DTO
 */
@Data
public class PointsExchangeDTO {

    /**
     * 兑换商品ID
     */
    @NotNull(message = "商品ID不能为空")
    private Long productId;

    /**
     * 收货人姓名（实物商品必填）
     */
    private String receiverName;

    /**
     * 收货人电话（实物商品必填）
     */
    private String receiverPhone;

    /**
     * 收货地址（实物商品必填）
     */
    private String receiverAddress;

    /**
     * 备注
     */
    private String remark;
}
