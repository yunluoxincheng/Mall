package org.ruikun.vo.admin;

import lombok.Data;

/**
 * 积分兑换订单分页VO（后台管理）
 */
@Data
public class AdminPointsExchangePageVO {

    /**
     * 兑换记录ID
     */
    private Long id;

    /**
     * 兑换单号
     */
    private String exchangeNo;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 使用积分
     */
    private Integer pointsUsed;

    /**
     * 兑换状态 0-待发货 1-已发货 2-已完成
     */
    private Integer status;

    /**
     * 状态描述
     */
    private String statusText;

    /**
     * 收货人姓名
     */
    private String receiverName;

    /**
     * 收货人电话
     */
    private String receiverPhone;

    /**
     * 收货地址
     */
    private String receiverAddress;

    /**
     * 创建时间
     */
    private String createTime;
}
