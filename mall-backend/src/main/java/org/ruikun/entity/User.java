package org.ruikun.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    private String password;

    private String nickname;

    private String phone;

    private String email;

    private String avatar;

    private Integer gender; // 0-未知 1-男 2-女

    private Integer role; // 0-普通用户 1-管理员

    private Integer status; // 0-禁用 1-启用

    private Integer points; // 积分（可用于兑换商品、优惠券等，可消耗）

    /**
     * 经验值（用于会员等级提升，不会因兑换商品而减少）
     */
    private Integer experience;

    private Integer level; // 等级

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer deleted;
}