package com.yysj.modules.contact.controller.cms;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yysj.common.Result;
import com.yysj.config.JwtConfig;
import com.yysj.modules.contact.dto.MessageQueryDTO;
import com.yysj.modules.contact.service.cms.IMessageService;
import com.yysj.modules.contact.vo.CmsMessageVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * CMS留言管理接口
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/cms/messages")
@RequiredArgsConstructor
public class CmsMessageController {

    private final IMessageService messageService;
    private final JwtConfig jwtConfig;

    /**
     * 留言列表（分页 + 搜索 + 状态筛选）
     */
    @GetMapping
    public Result<Page<CmsMessageVO>> page(MessageQueryDTO queryDTO) {
        return Result.ok(messageService.pageMessages(queryDTO));
    }

    /**
     * 标记留言已读
     */
    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        String username = getCurrentUsername();
        messageService.markAsRead(id);
        log.info("CMS_OPER: 标记留言已读, id={}, operator={}", id, username);
        return Result.ok(null);
    }

    /**
     * 删除留言（仅CMS_ADMIN可操作）
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_CMS_ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        String username = getCurrentUsername();
        messageService.deleteMessage(id);
        log.info("CMS_OPER: 删除留言, id={}, operator={}", id, username);
        return Result.ok(null);
    }

    /**
     * 从JWT获取当前用户名
     */
    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getCredentials() != null) {
            String token = auth.getCredentials().toString();
            return jwtConfig.getUsernameFromToken(token);
        }
        return null;
    }
}
