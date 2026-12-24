package org.xyc.clothes.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.xyc.clothes.model.po.UserPO;

/**
 * @author xuyachang
 * @date 2026-12-10
 */
@Mapper
public interface UserMapper extends BaseMapper<UserPO> {

}
