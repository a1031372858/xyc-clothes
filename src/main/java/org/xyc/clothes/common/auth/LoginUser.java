package org.xyc.clothes.common.auth;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.xyc.clothes.model.po.UserPO;

import java.util.Collection;
import java.util.Collections;

/**
 * 当前登录用户
 *
 * @author xuyachang
 * @date 2026-12-29
 */
public class LoginUser implements UserDetails {

    private static final long serialVersionUID = 1L;

    private final Long id;

    private final String phone;

    private final String passwordHash;

    private final String displayName;

    public LoginUser(UserPO user) {
        this.id = user.getId();
        this.phone = user.getPhone();
        this.passwordHash = user.getPasswordHash();
        this.displayName = user.getDisplayName();
    }

    public Long getId() {
        return id;
    }

    public String getPhone() {
        return phone;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return phone;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
