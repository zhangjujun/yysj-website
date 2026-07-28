package com.yysj.modules.cmsuser.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.yysj.modules.cmsuser.dao.CmsUserDao;
import com.yysj.modules.cmsuser.entity.CmsUser;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * CMS用户服务
 * 含初始化管理员账户逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CmsUserService {

    private final CmsUserDao cmsUserDao;
    private final BCryptPasswordEncoder passwordEncoder;

    private static final int MAX_LOGIN_FAIL_COUNT = 5;
    private static final int LOCK_MINUTES = 30;

    /**
     * 初始化管理员账户
     * 若不存在则创建默认管理员账户
     */
    @PostConstruct
    public void initAdminAccount() {
        // 检查是否已存在管理员
        Long adminCount = cmsUserDao.selectCount(
                new LambdaQueryWrapper<CmsUser>()
                        .eq(CmsUser::getUsername, "admin")
                        .eq(CmsUser::getIsDeleted, 0)
        );

        if (adminCount == 0) {
            CmsUser admin = new CmsUser();
            admin.setUsername("admin");
            // 默认密码: admin123
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setNickname("超级管理员");
            admin.setRole("cms_admin");
            admin.setLoginFailCount(0);
            admin.setIsDeleted(0);
            cmsUserDao.insert(admin);
            log.info("初始化管理员账户: username=admin, password=admin123");
        }
    }

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户实体，未找到返回null
     */
    public CmsUser findByUsername(String username) {
        return cmsUserDao.selectOne(
                new LambdaQueryWrapper<CmsUser>()
                        .eq(CmsUser::getUsername, username)
                        .eq(CmsUser::getIsDeleted, 0)
        );
    }

    /**
     * 检查账户是否已锁定
     * @param user 用户
     * @return true=已锁定, false=未锁定
     */
    public boolean isLocked(CmsUser user) {
        if (user.getLockUntil() == null) {
            return false;
        }
        return LocalDateTime.now().isBefore(user.getLockUntil());
    }

    /**
     * 登录失败处理
     * @param user 用户
     */
    public void handleLoginFail(CmsUser user) {
        int newFailCount = user.getLoginFailCount() + 1;

        if (newFailCount >= MAX_LOGIN_FAIL_COUNT) {
            // 锁定账户
            cmsUserDao.update(null,
                    new LambdaUpdateWrapper<CmsUser>()
                            .eq(CmsUser::getId, user.getId())
                            .set(CmsUser::getLoginFailCount, newFailCount)
                            .set(CmsUser::getLockUntil, LocalDateTime.now().plusMinutes(LOCK_MINUTES))
            );
            log.warn("账户已锁定: username={}, lockUntil={}", user.getUsername(),
                    LocalDateTime.now().plusMinutes(LOCK_MINUTES));
        } else {
            cmsUserDao.update(null,
                    new LambdaUpdateWrapper<CmsUser>()
                            .eq(CmsUser::getId, user.getId())
                            .set(CmsUser::getLoginFailCount, newFailCount)
            );
        }
    }

    /**
     * 登录成功处理
     * @param userId 用户ID
     */
    public void handleLoginSuccess(Long userId) {
        cmsUserDao.update(null,
                new LambdaUpdateWrapper<CmsUser>()
                        .eq(CmsUser::getId, userId)
                        .set(CmsUser::getLoginFailCount, 0)
                        .set(CmsUser::getLockUntil, null)
        );
    }

    /**
     * 验证密码
     * @param rawPassword 原始密码
     * @param encodedPassword 加密密码
     * @return true=匹配, false=不匹配
     */
    public boolean matchPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}
