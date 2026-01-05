package org.ruikun.dto.admin;

import lombok.Data;

/**
 * 积分兑换订单查询DTO（后台管理）
 */
@Data
public class PointsExchangeQueryDTO {

    /**
     * 页码
     */
    private Integer pageNum = 1;

    /**
     * 页大小
     */
    private Integer pageSize = 10;

    /**
     * 兑换单号
     */
    private String exchangeNo;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 兑换状态 0-待发货 1-已发货 2-已完成
     */
    private Integer status;
}
