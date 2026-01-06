package org.ruikun.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.ruikun.common.Result;
import org.ruikun.common.ResponseCode;
import org.ruikun.service.IPointsService;
import org.ruikun.vo.PointsRecordVO;
import org.ruikun.vo.PointsRecordsPageVO;
import org.springframework.web.bind.annotation.*;

/**
 * 积分控制器
 */
@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
public class PointsController {

    private final IPointsService pointsService;

    /**
     * 分页查询积分记录
     */
    @GetMapping("/records")
    public Result<Page<PointsRecordVO>> getPointsRecords(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(ResponseCode.UNAUTHORIZED);
        }
        Page<PointsRecordVO> records = pointsService.getPointsRecords(userId, pageNum, pageSize);
        return Result.success(records);
    }

    /**
     * 分页查询积分记录（包含统计数据，支持筛选）
     */
    @GetMapping("/records/page")
    public Result<PointsRecordsPageVO> getPointsRecordsPage(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) String month) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(ResponseCode.UNAUTHORIZED);
        }
        PointsRecordsPageVO pageVO = pointsService.getPointsRecordsPage(userId, pageNum, pageSize, type, month);
        return Result.success(pageVO);
    }
}
