package com.yysj.modules.auth.controller;

import com.yysj.modules.auth.dto.LoginRequest;
import com.yysj.modules.auth.dto.LoginResponse;
import com.yysj.modules.auth.service.IAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证控制器
 * CMS管理员登录
 */
@Tag(name = "CMS认证", description = "CMS管理员登录认证接口")
@RestController
@RequestMapping("/api/v1/cms/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IAuthService authService;

    @Operation(summary = "管理员登录", description = "使用用户名密码登录，获得JWT访问令牌")
    @PostMapping("/login")
    public com.yysj.common.Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return com.yysj.common.Result.ok(response);
    }
}
