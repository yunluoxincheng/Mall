package org.ruikun.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.ruikun.entity.Favorite;

/**
 * 商品收藏Mapper
 */
@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {

    /**
     * 物理删除收藏记录（用于处理重复记录）
     */
    @Delete("DELETE FROM favorite WHERE id = #{id}")
    int physicalDelete(@Param("id") Long id);
}
