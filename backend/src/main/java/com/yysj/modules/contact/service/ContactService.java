package com.yysj.modules.contact.service;

import com.yysj.common.BusinessException;
import com.yysj.modules.contact.dao.ContactMessageDao;
import com.yysj.modules.contact.dto.ContactRequest;
import com.yysj.modules.contact.entity.ContactMessage;
import com.yysj.util.HtmlUtils;
import com.yysj.util.RateLimitUtils;
import com.yysj.util.SecurityLogUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 联系留言服务
 * XSS转义 + IP频率限制
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactMessageDao contactMessageDao;

    /**
     * 提交留言
     * @param request 留言请求
     * @param clientIp 客户端IP
     * @return 提交结果
     */
    public boolean submitMessage(ContactRequest request, String clientIp) {
        // 1. 检查IP频率限制
        if (RateLimitUtils.isRateLimited(clientIp)) {
            SecurityLogUtils.logRateLimitTrigger(clientIp);
            throw new BusinessException(429, "操作过于频繁，请稍后再试");
        }

        // 2. 创建留言实体
        ContactMessage message = new ContactMessage();
        message.setName(HtmlUtils.escape(request.getName()));
        message.setEmail(HtmlUtils.escape(request.getEmail()));
        message.setMessage(HtmlUtils.escape(request.getMessage()));
        message.setIsRead(0);
        message.setCreateTime(LocalDateTime.now());

        // 3. 保存留言
        contactMessageDao.insert(message);

        log.info("留言提交成功: id={}, name={}, ip={}", message.getId(), message.getName(), clientIp);
        return true;
    }

    /**
     * 获取频率限制剩余尝试次数
     */
    public int getRemainingAttempts(String clientIp) {
        return RateLimitUtils.getRemainingAttempts(clientIp);
    }
}
