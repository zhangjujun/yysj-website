package com.yysj.modules.auth.service;

import com.yysj.common.ErrorCode;
import com.yysj.config.JwtConfig;
import com.yysj.modules.auth.dto.LoginRequest;
import com.yysj.modules.auth.dto.LoginResponse;
import com.yysj.modules.cmsuser.entity.CmsUser;
import com.yysj.modules.cmsuser.service.CmsUserService;
import com.yysj.util.SecurityLogUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 认证服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private final CmsUserService cmsUserService;
    private final JwtConfig jwtConfig;

    private static final int ACCOUNT_LOCKED_CODE = 20002;
    private static final int AUTH_FAIL_CODE = 20001;

    @Override
    public LoginResponse login(LoginRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();
        String clientIp = getClientIp();

        // 1. 查询用户
        CmsUser user = cmsUserService.findByUsername(username);

        if (user == null) {
            // 用户不存在 - 返回统一的错误消息，防止用户名枚举
            SecurityLogUtils.logLoginFail(username, "用户不存在", clientIp);
            throw new com.yysj.common.BusinessException(ErrorCode.AUTH_FAIL, "用户名或密码错误");
        }

        // 2. 检查账户是否锁定
        if (cmsUserService.isLocked(user)) {
            SecurityLogUtils.logLoginFail(username, "账户已锁定", clientIp);
            throw new com.yysj.common.BusinessException(ACCOUNT_LOCKED_CODE, "账户已锁定，请30分钟后重试");
        }

        // 3. 校验密码
        if (!cmsUserService.matchPassword(password, user.getPassword())) {
            // 密码错误，记录失败次数
            cmsUserService.handleLoginFail(user);
            SecurityLogUtils.logLoginFail(username, "密码错误", clientIp);
            throw new com.yysj.common.BusinessException(ErrorCode.AUTH_FAIL, "用户名或密码错误");
        }

        // 4. 登录成功
        cmsUserService.handleLoginSuccess(user.getId());
        String token = jwtConfig.generateToken(username, user.getRole());

        SecurityLogUtils.logLoginSuccess(username, user.getRole(), clientIp);
        log.info("CMS用户登录成功: username={}, role={}", username, user.getRole());

        return new LoginResponse(token, jwtConfig.getExpiration());
    }

    private String getClientIp() {
        // 从当前请求上下文获取IP（通过RequestContextHolder或注入Request）
        // 此处简化处理，实际应从HttpServletRequest获取
        return "0.0.0.0";
    }
}
