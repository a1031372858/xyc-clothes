package org.xyc.clothes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.xyc.clothes.common.auth.CurrentUser;
import org.xyc.clothes.common.auth.LoginUser;
import org.xyc.clothes.common.exception.AuthException;
import org.xyc.clothes.excel.ExcelHelper;
import org.xyc.clothes.mapper.UserMapper;
import org.xyc.clothes.model.po.UserPO;
import org.xyc.clothes.model.request.ChangePasswordRequest;
import org.xyc.clothes.model.request.LoginRequest;
import org.xyc.clothes.model.request.ProfileRequest;
import org.xyc.clothes.model.request.RegisterRequest;
import org.xyc.clothes.model.vo.AuthUserVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/**
 * 注册、登录、当前用户资料和修改密码
 *
 * @author xuyachang
 * @date 2026-12-29
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private static final int MAX_PASSWORD_LENGTH = 64;

    private static final int MAX_NICKNAME_LENGTH = 64;

    private static final String GENDER_MALE = "MALE";

    private static final String GENDER_FEMALE = "FEMALE";

    private static final String GENDER_OTHER = "OTHER";

    private final UserMapper userMapper;

    private final PasswordEncoder passwordEncoder;

    public AuthUserVO register(RegisterRequest request, HttpServletRequest httpRequest) {
        if (request == null) {
            throw new AuthException("请填写注册信息");
        }
        String phone = requirePhone(request.getPhone());
        String password = requirePassword(request.getPassword());
        requireConfirmPassword(password, request.getConfirmPassword());
        if (findByPhone(phone) != null) {
            throw new AuthException("手机号已注册");
        }
        LocalDateTime now = LocalDateTime.now();
        UserPO user = new UserPO();
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setDisplayName(defaultNickname(phone));
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        userMapper.insert(user);
        login(user, httpRequest);
        return toVO(user);
    }

    public AuthUserVO login(LoginRequest request, HttpServletRequest httpRequest) {
        if (request == null) {
            throw new AuthException("请填写手机号和密码");
        }
        String phone = requirePhone(request.getPhone());
        String password = request.getPassword() == null ? "" : request.getPassword();
        UserPO user = findByPhone(phone);
        if (user == null || !passwordMatches(password, user)) {
            throw new AuthException("手机号或密码不正确");
        }
        login(user, httpRequest);
        return toVO(user);
    }

    public AuthUserVO current() {
        return toVO(requireCurrentUser());
    }

    /**
     * 保存当前登录用户的昵称、性别和生日。性别和生日可空，空则清空
     */
    @Transactional(rollbackFor = Exception.class)
    public AuthUserVO updateProfile(ProfileRequest request, HttpServletRequest httpRequest) {
        if (request == null) {
            throw new AuthException("请填写个人信息");
        }
        UserPO user = requireCurrentUser();
        String nickname = requireNickname(request.getNickname());
        String gender = normalizeGender(request.getGender());
        LocalDate birthday = parseBirthday(request.getBirthday());
        LocalDateTime now = LocalDateTime.now();
        userMapper.update(null, new LambdaUpdateWrapper<UserPO>()
                .eq(UserPO::getId, user.getId())
                .set(UserPO::getDisplayName, nickname)
                .set(UserPO::getGender, gender)
                .set(UserPO::getBirthday, birthday)
                .set(UserPO::getUpdatedAt, now));
        user.setDisplayName(nickname);
        user.setGender(gender);
        user.setBirthday(birthday);
        user.setUpdatedAt(now);
        login(user, httpRequest);
        return toVO(user);
    }

    /**
     * 校验当前密码后，把当前登录用户的密码改成新密码
     */
    @Transactional(rollbackFor = Exception.class)
    public AuthUserVO changePassword(ChangePasswordRequest request, HttpServletRequest httpRequest) {
        if (request == null) {
            throw new AuthException("请填写密码信息");
        }
        UserPO user = requireCurrentUser();
        String oldPassword = request.getOldPassword() == null ? "" : request.getOldPassword();
        if (oldPassword.isEmpty()) {
            throw new AuthException("请输入当前密码");
        }
        if (!passwordMatches(oldPassword, user)) {
            throw new AuthException("当前密码不正确");
        }
        String newPassword = requirePassword(request.getNewPassword());
        requireConfirmPassword(newPassword, request.getConfirmPassword());
        if (oldPassword.equals(newPassword)) {
            throw new AuthException("新密码不能与当前密码相同");
        }
        LocalDateTime now = LocalDateTime.now();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(now);
        userMapper.updateById(user);
        login(user, httpRequest);
        return toVO(user);
    }

    private void login(UserPO user, HttpServletRequest httpRequest) {
        LoginUser principal = new LoginUser(user);
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
    }

    private boolean passwordMatches(String password, UserPO user) {
        String stored = user.getPasswordHash();
        if (ExcelHelper.blank(stored) || password == null) {
            return false;
        }
        if (isBcrypt(stored)) {
            return passwordEncoder.matches(password, stored);
        }
        if (!stored.equals(password)) {
            return false;
        }
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        return true;
    }

    private boolean isBcrypt(String stored) {
        return stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$");
    }

    private UserPO findByPhone(String phone) {
        return userMapper.selectOne(new LambdaQueryWrapper<UserPO>().eq(UserPO::getPhone, phone));
    }

    private UserPO requireCurrentUser() {
        UserPO user = userMapper.selectById(CurrentUser.id());
        if (user == null) {
            throw new AuthException("请先登录");
        }
        return user;
    }

    private String requirePhone(String phone) {
        String value = ExcelHelper.trimToNull(phone);
        if (value == null) {
            throw new AuthException("手机号不能为空");
        }
        if (!value.matches("1\\d{10}")) {
            throw new AuthException("手机号格式不正确");
        }
        return value;
    }

    private String requirePassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new AuthException("密码不能为空");
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new AuthException("密码不能少于6位");
        }
        if (password.length() > MAX_PASSWORD_LENGTH) {
            throw new AuthException("密码不能超过64位");
        }
        return password;
    }

    private void requireConfirmPassword(String password, String confirmPassword) {
        if (confirmPassword == null || confirmPassword.isEmpty()) {
            throw new AuthException("请再次输入密码");
        }
        if (!password.equals(confirmPassword)) {
            throw new AuthException("两次密码不一致");
        }
    }

    private String requireNickname(String nickname) {
        String value = ExcelHelper.trimToNull(nickname);
        if (value == null) {
            throw new AuthException("昵称不能为空");
        }
        if (value.length() > MAX_NICKNAME_LENGTH) {
            throw new AuthException("昵称不能超过64个字符");
        }
        return value;
    }

    private String normalizeGender(String gender) {
        String value = ExcelHelper.trimToNull(gender);
        if (value == null) {
            return null;
        }
        if (GENDER_MALE.equals(value) || GENDER_FEMALE.equals(value) || GENDER_OTHER.equals(value)) {
            return value;
        }
        throw new AuthException("性别只能是男、女或其他");
    }

    private LocalDate parseBirthday(String birthday) {
        String value = ExcelHelper.trimToNull(birthday);
        if (value == null) {
            return null;
        }
        LocalDate date;
        try {
            date = LocalDate.parse(value);
        } catch (DateTimeParseException ex) {
            throw new AuthException("生日格式不正确");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new AuthException("生日不能晚于今天");
        }
        return date;
    }

    private String defaultNickname(String phone) {
        return "用户" + phone.substring(phone.length() - 4);
    }

    private AuthUserVO toVO(UserPO user) {
        AuthUserVO vo = new AuthUserVO();
        vo.setId(user.getId());
        vo.setPhone(user.getPhone());
        vo.setNickname(user.getDisplayName());
        vo.setGender(user.getGender());
        vo.setBirthday(user.getBirthday() == null ? null : user.getBirthday().toString());
        return vo;
    }
}
