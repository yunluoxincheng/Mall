package org.ruikun.dto.admin;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 积分兑换发货DTO（后台管理）
 */
@Data
public class PointsExchangeShipDTO {

    /**
     * 兑换记录ID
     */
    @NotNull(message = "兑换记录ID不能为空")
    private Long exchangeId;

    /**
     * 物流单号
     */
    private String trackingNumber;
}
