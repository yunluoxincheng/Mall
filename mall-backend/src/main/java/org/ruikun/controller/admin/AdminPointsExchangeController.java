package org.ruikun.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.ruikun.common.PageResult;
import org.ruikun.common.Result;
import org.ruikun.dto.admin.PointsExchangeQueryDTO;
import org.ruikun.dto.admin.PointsExchangeShipDTO;
import org.ruikun.service.IAdminPointsExchangeService;
import org.ruikun.vo.admin.AdminPointsExchangePageVO;
import org.ruikun.vo.admin.AdminPointsExchangeVO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 积分兑换订单管理控制器（后台管理）
 */
@RestController
@RequestMapping("/api/admin/points-exchange")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminPointsExchangeController {

    private final IAdminPointsExchangeService adminPointsExchangeService;

    /**
     * 分页查询兑换记录
     */
    @GetMapping
    public Result<PageResult<AdminPointsExchangePageVO>> getExchangePage(PointsExchangeQueryDTO queryDTO) {
        Page<AdminPointsExchangePageVO> page = adminPointsExchangeService.getExchangePage(queryDTO);
        PageResult<AdminPointsExchangePageVO> pageResult = new PageResult<>(
                page.getTotal(),
                page.getRecords(),
                (int) page.getCurrent(),
                (int) page.getSize()
        );
        return Result.success(pageResult);
    }

    /**
     * 获取兑换详情
     */
    @GetMapping("/{exchangeId}")
    public Result<AdminPointsExchangeVO> getExchangeDetail(@PathVariable Long exchangeId) {
        AdminPointsExchangeVO detail = adminPointsExchangeService.getExchangeDetail(exchangeId);
        return Result.success(detail);
    }

    /**
     * 发货
     */
    @PutMapping("/ship")
    public Result<Void> shipExchange(@Valid @RequestBody PointsExchangeShipDTO shipDTO) {
        adminPointsExchangeService.shipExchange(shipDTO);
        return Result.success();
    }

    /**
     * 完成订单
     */
    @PutMapping("/{exchangeId}/complete")
    public Result<Void> completeExchange(@PathVariable Long exchangeId) {
        adminPointsExchangeService.completeExchange(exchangeId);
        return Result.success();
    }
}
