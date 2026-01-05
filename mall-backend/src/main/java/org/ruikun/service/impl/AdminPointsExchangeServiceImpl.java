package org.ruikun.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.ruikun.common.ResponseCode;
import org.ruikun.dto.admin.PointsExchangeQueryDTO;
import org.ruikun.dto.admin.PointsExchangeShipDTO;
import org.ruikun.entity.PointsExchange;
import org.ruikun.entity.PointsProduct;
import org.ruikun.entity.User;
import org.ruikun.exception.BusinessException;
import org.ruikun.mapper.PointsExchangeMapper;
import org.ruikun.mapper.PointsProductMapper;
import org.ruikun.mapper.UserMapper;
import org.ruikun.service.IAdminPointsExchangeService;
import org.ruikun.vo.admin.AdminPointsExchangePageVO;
import org.ruikun.vo.admin.AdminPointsExchangeVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 积分兑换管理服务实现类（后台管理）
 */
@Service
@RequiredArgsConstructor
public class AdminPointsExchangeServiceImpl implements IAdminPointsExchangeService {

    private final PointsExchangeMapper pointsExchangeMapper;
    private final UserMapper userMapper;
    private final PointsProductMapper pointsProductMapper;

    @Override
    public Page<AdminPointsExchangePageVO> getExchangePage(PointsExchangeQueryDTO queryDTO) {
        Page<PointsExchange> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<PointsExchange> wrapper = new LambdaQueryWrapper<>();
        if (queryDTO.getExchangeNo() != null) {
            wrapper.like(PointsExchange::getExchangeNo, queryDTO.getExchangeNo());
        }
        if (queryDTO.getUserId() != null) {
            wrapper.eq(PointsExchange::getUserId, queryDTO.getUserId());
        }
        if (queryDTO.getProductName() != null) {
            wrapper.like(PointsExchange::getProductName, queryDTO.getProductName());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(PointsExchange::getStatus, queryDTO.getStatus());
        }
        wrapper.orderByDesc(PointsExchange::getCreateTime);

        Page<PointsExchange> exchangePage = pointsExchangeMapper.selectPage(page, wrapper);

        // 转换为分页VO
        Page<AdminPointsExchangePageVO> voPage = new Page<>();
        BeanUtils.copyProperties(exchangePage, voPage, "records");

        List<AdminPointsExchangePageVO> voList = exchangePage.getRecords().stream()
                .map(this::convertToPageVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public AdminPointsExchangeVO getExchangeDetail(Long exchangeId) {
        PointsExchange exchange = pointsExchangeMapper.selectById(exchangeId);
        if (exchange == null) {
            throw new BusinessException(ResponseCode.POINTS_PRODUCT_NOT_FOUND, "兑换记录不存在");
        }
        return convertToDetailVO(exchange);
    }

    @Override
    public void shipExchange(PointsExchangeShipDTO shipDTO) {
        PointsExchange exchange = pointsExchangeMapper.selectById(shipDTO.getExchangeId());
        if (exchange == null) {
            throw new BusinessException(ResponseCode.POINTS_PRODUCT_NOT_FOUND, "兑换记录不存在");
        }
        if (exchange.getStatus() != 0) {
            throw new BusinessException(ResponseCode.VALIDATION_ERROR, "订单状态不正确，无法发货");
        }

        // 更新状态为已发货
        exchange.setStatus(1);
        exchange.setTrackingNumber(shipDTO.getTrackingNumber());
        exchange.setShipTime(LocalDateTime.now());
        pointsExchangeMapper.updateById(exchange);
    }

    @Override
    public void completeExchange(Long exchangeId) {
        PointsExchange exchange = pointsExchangeMapper.selectById(exchangeId);
        if (exchange == null) {
            throw new BusinessException(ResponseCode.POINTS_PRODUCT_NOT_FOUND, "兑换记录不存在");
        }
        if (exchange.getStatus() != 1) {
            throw new BusinessException(ResponseCode.VALIDATION_ERROR, "订单状态不正确，无法完成");
        }

        // 更新状态为已完成
        exchange.setStatus(2);
        exchange.setCompleteTime(LocalDateTime.now());
        pointsExchangeMapper.updateById(exchange);
    }

    /**
     * 转换为分页VO
     */
    private AdminPointsExchangePageVO convertToPageVO(PointsExchange exchange) {
        AdminPointsExchangePageVO vo = new AdminPointsExchangePageVO();
        vo.setId(exchange.getId());
        vo.setExchangeNo(exchange.getExchangeNo());
        vo.setUserId(exchange.getUserId());

        // 获取用户名
        User user = userMapper.selectById(exchange.getUserId());
        if (user != null) {
            vo.setUsername(user.getUsername());
        }

        vo.setProductName(exchange.getProductName());
        vo.setPointsUsed(exchange.getPointsUsed());
        vo.setStatus(exchange.getStatus());
        vo.setStatusText(getStatusText(exchange.getStatus()));
        vo.setReceiverName(exchange.getReceiverName());
        vo.setReceiverPhone(exchange.getReceiverPhone());
        vo.setReceiverAddress(exchange.getReceiverAddress());

        if (exchange.getCreateTime() != null) {
            vo.setCreateTime(exchange.getCreateTime().toString());
        }

        return vo;
    }

    /**
     * 转换为详情VO
     */
    private AdminPointsExchangeVO convertToDetailVO(PointsExchange exchange) {
        AdminPointsExchangeVO vo = new AdminPointsExchangeVO();
        BeanUtils.copyProperties(exchange, vo);
        vo.setStatusText(getStatusText(exchange.getStatus()));

        // 获取用户名
        User user = userMapper.selectById(exchange.getUserId());
        if (user != null) {
            vo.setUsername(user.getUsername());
        }

        return vo;
    }

    /**
     * 获取状态描述
     */
    private String getStatusText(Integer status) {
        switch (status) {
            case 0: return "待发货";
            case 1: return "已发货";
            case 2: return "已完成";
            default: return "未知状态";
        }
    }
}
