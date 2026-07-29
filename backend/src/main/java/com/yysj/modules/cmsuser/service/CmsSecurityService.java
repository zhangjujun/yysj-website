package com.yysj.modules.cmsuser.service;

import com.yysj.modules.cmsuser.entity.CmsUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * CMS安全服务
 * 提供当前登录用户的查询
 */
@Service
@RequiredArgsConstructor
public class CmsSecurityService {

    private final CmsUserService cmsUserService;

    /**
     * 根据用户名获取用户ID
     */
    public Long getUserIdByUsername(String username) {
        CmsUser user = cmsUserService.findByUsername(username);
        return user != null ? user.getId() : null;
    }
}
