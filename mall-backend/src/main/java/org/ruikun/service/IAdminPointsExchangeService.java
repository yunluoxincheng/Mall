package org.ruikun.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.ruikun.dto.admin.PointsExchangeQueryDTO;
import org.ruikun.dto.admin.PointsExchangeShipDTO;
import org.ruikun.vo.admin.AdminPointsExchangePageVO;
import org.ruikun.vo.admin.AdminPointsExchangeVO;

/**
 * 积分兑换管理服务接口（后台管理）
 */
public interface IAdminPointsExchangeService {

    /**
     * 分页查询兑换记录
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    Page<AdminPointsExchangePageVO> getExchangePage(PointsExchangeQueryDTO queryDTO);

    /**
     * 获取兑换详情
     *
     * @param exchangeId 兑换记录ID
     * @return 兑换详情
     */
    AdminPointsExchangeVO getExchangeDetail(Long exchangeId);

    /**
     * 发货
     *
     * @param shipDTO 发货信息
     */
    void shipExchange(PointsExchangeShipDTO shipDTO);

    /**
     * 完成订单
     *
     * @param exchangeId 兑换记录ID
     */
    void completeExchange(Long exchangeId);
}
