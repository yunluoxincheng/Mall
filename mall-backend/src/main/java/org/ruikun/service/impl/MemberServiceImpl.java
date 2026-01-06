package org.ruikun.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.ruikun.common.ResponseCode;
import org.ruikun.entity.MemberLevel;
import org.ruikun.entity.User;
import org.ruikun.exception.BusinessException;
import org.ruikun.mapper.MemberLevelMapper;
import org.ruikun.mapper.UserMapper;
import org.ruikun.service.IMemberService;
import org.ruikun.vo.MemberLevelVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 会员服务实现类
 */
@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements IMemberService {

    private final MemberLevelMapper memberLevelMapper;
    private final UserMapper userMapper;
    private final org.ruikun.service.ICouponService couponService;
    private final org.ruikun.mapper.CouponTemplateMapper couponTemplateMapper;

    @Override
    public List<MemberLevelVO> getAllMemberLevels() {
        LambdaQueryWrapper<MemberLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberLevel::getStatus, 1)
               .orderByAsc(MemberLevel::getLevel);

        List<MemberLevel> levels = memberLevelMapper.selectList(wrapper);

        return levels.stream().map(level -> {
            MemberLevelVO vo = new MemberLevelVO();
            BeanUtils.copyProperties(level, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public MemberLevel getMemberLevelByPoints(Integer points) {
        final int actualPoints = points == null ? 0 : points;

        LambdaQueryWrapper<MemberLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberLevel::getStatus, 1)
               .le(MemberLevel::getMinPoints, actualPoints)
               .and(w -> w.isNull(MemberLevel::getMaxPoints)
                       .or()
                       .ge(MemberLevel::getMaxPoints, actualPoints))
               .orderByDesc(MemberLevel::getMinPoints)
               .last("LIMIT 1");

        return memberLevelMapper.selectOne(wrapper);
    }

    @Override
    public MemberLevel getMemberLevelByExperience(Integer experience) {
        final int actualExperience = experience == null ? 0 : experience;

        LambdaQueryWrapper<MemberLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberLevel::getStatus, 1)
               .le(MemberLevel::getMinExperience, actualExperience)
               .and(w -> w.isNull(MemberLevel::getMaxExperience)
                       .or()
                       .ge(MemberLevel::getMaxExperience, actualExperience))
               .orderByDesc(MemberLevel::getMinExperience)
               .last("LIMIT 1");

        return memberLevelMapper.selectOne(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkAndUpgradeMember(Long userId) {
        // 获取用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResponseCode.USER_NOT_FOUND, "用户不存在");
        }

        // 获取当前经验值对应的会员等级
        Integer userExperience = user.getExperience() == null ? 0 : user.getExperience();
        MemberLevel targetLevel = getMemberLevelByExperience(userExperience);
        if (targetLevel == null) {
            return;
        }

        // 如果当前等级与目标等级不同，则升级
        if (!targetLevel.getLevel().equals(user.getLevel())) {
            Integer oldLevel = user.getLevel();
            user.setLevel(targetLevel.getLevel());
            userMapper.updateById(user);

            // 升级后自动发放该等级的专属优惠券
            try {
                LambdaQueryWrapper<org.ruikun.entity.CouponTemplate> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(org.ruikun.entity.CouponTemplate::getType, 4) // 4-会员专属券
                        .eq(org.ruikun.entity.CouponTemplate::getStatus, 1) // 上架中
                        .eq(org.ruikun.entity.CouponTemplate::getMemberLevel, targetLevel.getLevel()) // 对应等级
                        .last("LIMIT 1");
                org.ruikun.entity.CouponTemplate memberCoupon = couponTemplateMapper.selectOne(wrapper);
                if (memberCoupon != null) {
                    couponService.issueCoupon(userId, memberCoupon.getId());
                }
            } catch (Exception e) {
                // 发放优惠券失败不影响升级流程
            }
        }
    }

    @Override
    public MemberLevelVO getMemberLevelByUserId(Long userId) {
        // 获取用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResponseCode.USER_NOT_FOUND, "用户不存在");
        }

        // 先检查并自动升级（如果经验值足够）
        checkAndUpgradeMember(userId);

        // 重新获取用户信息（可能已升级）
        user = userMapper.selectById(userId);

        // 获取当前经验值对应的会员等级
        Integer userExperience = user.getExperience() == null ? 0 : user.getExperience();
        MemberLevel memberLevel = getMemberLevelByExperience(userExperience);
        if (memberLevel == null) {
            return null;
        }

        // 转换为VO
        MemberLevelVO vo = new MemberLevelVO();
        BeanUtils.copyProperties(memberLevel, vo);
        vo.setCurrentPoints(user.getPoints());
        vo.setIsCurrentLevel(memberLevel.getLevel().equals(user.getLevel()));

        // 填充经验值相关字段
        vo.setExperience(userExperience);
        vo.setMinExperience(memberLevel.getMinExperience());
        vo.setMaxExperience(memberLevel.getMaxExperience());

        // 计算距离下一等级所需的经验值
        MemberLevel nextLevel = getNextLevel(memberLevel.getLevel());
        if (nextLevel != null) {
            Integer experienceNeeded = nextLevel.getMinExperience() - userExperience;
            int experienceToNextLevel = experienceNeeded > 0 ? experienceNeeded : 0;
            vo.setExperienceToNextLevel(experienceToNextLevel);
        } else {
            // 已经是最高等级
            vo.setExperienceToNextLevel(0);
            vo.setMaxExperience(null); // 最高等级没有上限
        }

        return vo;
    }

    @Override
    public Double getMemberDiscount(Long userId) {
        // 获取用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResponseCode.USER_NOT_FOUND, "用户不存在");
        }

        // 获取会员等级（基于经验值）
        Integer userExperience = user.getExperience() == null ? 0 : user.getExperience();
        MemberLevel memberLevel = getMemberLevelByExperience(userExperience);
        if (memberLevel == null) {
            return 1.0; // 无等级，无折扣
        }

        // 返回折扣率
        return memberLevel.getDiscount().doubleValue();
    }

    /**
     * 获取下一等级
     */
    private MemberLevel getNextLevel(Integer currentLevel) {
        LambdaQueryWrapper<MemberLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberLevel::getStatus, 1)
               .gt(MemberLevel::getLevel, currentLevel)
               .orderByAsc(MemberLevel::getLevel)
               .last("LIMIT 1");

        return memberLevelMapper.selectOne(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addExperience(Long userId, Integer experience, String source) {
        if (userId == null || experience == null || experience <= 0) {
            return;
        }

        // 获取用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResponseCode.USER_NOT_FOUND, "用户不存在");
        }

        // 增加经验值
        Integer currentExperience = user.getExperience() == null ? 0 : user.getExperience();
        user.setExperience(currentExperience + experience);
        userMapper.updateById(user);

        // 检查并升级
        checkAndUpgradeMember(userId);
    }
}
