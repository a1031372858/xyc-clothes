package org.xyc.clothes.common.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.xyc.clothes.mapper.UserMapper;
import org.xyc.clothes.model.po.UserPO;

/**
 * 按手机号加载登录用户
 *
 * @author xuyachang
 * @date 2026-12-29
 */
@Service
@RequiredArgsConstructor
public class DbUserDetailsService implements UserDetailsService {

    private final UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String phone) throws UsernameNotFoundException {
        UserPO user = userMapper.selectOne(new LambdaQueryWrapper<UserPO>().eq(UserPO::getPhone, phone));
        if (user == null) {
            throw new UsernameNotFoundException("手机号或密码不正确");
        }
        return new LoginUser(user);
    }
}
