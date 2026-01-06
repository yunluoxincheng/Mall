package org.ruikun.service;

import org.ruikun.entity.MemberLevel;
import org.ruikun.vo.MemberLevelVO;

import java.util.List;

/**
 * 会员服务接口
 */
public interface IMemberService {

    /**
     * 获取所有会员等级配置
     */
    List<MemberLevelVO> getAllMemberLevels();

    /**
     * 根据用户积分获取对应的会员等级
     * @deprecated 使用 getMemberLevelByExperience 代替
     */
    @Deprecated
    MemberLevel getMemberLevelByPoints(Integer points);

    /**
     * 根据用户经验值获取对应的会员等级
     */
    MemberLevel getMemberLevelByExperience(Integer experience);

    /**
     * 检查用户是否可以升级，如果可以则升级
     */
    void checkAndUpgradeMember(Long userId);

    /**
     * 增加用户经验值并检查升级
     * @param userId 用户ID
     * @param experience 增加的经验值
     * @param source 经验来源（订单、签到、评价等）
     */
    void addExperience(Long userId, Integer experience, String source);

    /**
     * 根据用户ID获取会员等级
     */
    MemberLevelVO getMemberLevelByUserId(Long userId);

    /**
     * 获取会员折扣率
     */
    Double getMemberDiscount(Long userId);
}
