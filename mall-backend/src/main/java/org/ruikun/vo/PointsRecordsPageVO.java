package org.ruikun.vo;

import lombok.Data;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 积分记录分页响应VO
 * 包含统计数据和记录列表
 */
@Data
public class PointsRecordsPageVO {
    /**
     * 当前积分
     */
    private Integer currentPoints;

    /**
     * 本月获得积分
     */
    private Integer monthEarned;

    /**
     * 本月消耗积分
     */
    private Integer monthSpent;

    /**
     * 积分记录列表
     */
    private Page<PointsRecordVO> records;

    /**
     * 总记录数（用于分页）
     */
    private Long total;
}
