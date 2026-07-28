package com.yysj.modules.auth.service;

import com.yysj.modules.auth.dto.LoginRequest;
import com.yysj.modules.auth.dto.LoginResponse;

/**
 * 认证服务接口
 */
public interface IAuthService {

    /**
     * CMS管理员登录
     * @param request 登录请求
     * @return 登录响应（包含JWT Token）
     */
    LoginResponse login(LoginRequest request);
}
