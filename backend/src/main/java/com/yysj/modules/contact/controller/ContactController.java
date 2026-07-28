package com.yysj.modules.contact.controller;

import com.yysj.common.Result;
import com.yysj.modules.contact.dto.ContactRequest;
import com.yysj.modules.contact.service.ContactService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 联系留言控制器
 * 前台公开接口，无需JWT认证
 */
@Tag(name = "联系留言", description = "前台留言提交接口")
@RestController
@RequestMapping("/api/v1/contact")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    @Operation(summary = "提交留言", description = "访客提交联系留言，受IP频率限制（60秒内最多3次）")
    @PostMapping
    public Result<Void> submitMessage(
            @Valid @RequestBody ContactRequest request,
            HttpServletRequest httpRequest) {

        String clientIp = getClientIp(httpRequest);
        contactService.submitMessage(request, clientIp);
        return Result.ok();
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
