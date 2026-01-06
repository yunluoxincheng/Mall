package org.ruikun.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String nickname;
    private String phone;
    private String email;
    private String avatar;
    private Integer gender;
    private Integer role;
    private Integer status;
    private Integer points;
    /**
     * 经验值（用于会员等级提升，不会因兑换商品而减少）
     */
    private Integer experience;
    private Integer level;
    private LocalDateTime createTime;
}