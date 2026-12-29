package org.xyc.clothes.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.xyc.clothes.model.po.ItemPO;

import java.util.List;

/**
 * @author xuyachang
 * @date 2026-12-10
 */
@Mapper
public interface ItemMapper extends BaseMapper<ItemPO> {

    /**
     * 查询用户衣服的当前价格和分类，包含已软删除的衣服，供穿衣记录展示和按分类排序。
     */
    @InterceptorIgnore(others = "logicDelete@true")
    @Select("SELECT id, price, category FROM items WHERE user_id = #{userId}")
    List<ItemPO> selectIdPriceCategoryIncludingDeleted(@Param("userId") Long userId);
}
