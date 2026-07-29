package com.yysj.modules.contact.service.cms.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yysj.common.BusinessException;
import com.yysj.modules.contact.constant.MessageErrorCode;
import com.yysj.modules.contact.dao.ContactMessageDao;
import com.yysj.modules.contact.dto.MessageQueryDTO;
import com.yysj.modules.contact.entity.ContactMessage;
import com.yysj.modules.contact.service.cms.IMessageService;
import com.yysj.modules.contact.vo.CmsMessageVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * CMS留言管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements IMessageService {

    private final ContactMessageDao contactMessageDao;

    @Override
    public Page<CmsMessageVO> pageMessages(MessageQueryDTO queryDTO) {
        int pageNum = queryDTO.getPageNum() != null ? queryDTO.getPageNum() : 1;
        int pageSize = queryDTO.getPageSize() != null ? queryDTO.getPageSize() : 10;
        Page<ContactMessage> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<ContactMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContactMessage::getIsDeleted, 0);

        if (StringUtils.hasText(queryDTO.getName())) {
            wrapper.like(ContactMessage::getName, queryDTO.getName());
        }
        if (StringUtils.hasText(queryDTO.getEmail())) {
            wrapper.like(ContactMessage::getEmail, queryDTO.getEmail());
        }
        if (queryDTO.getIsRead() != null) {
            wrapper.eq(ContactMessage::getIsRead, queryDTO.getIsRead());
        }

        wrapper.orderByDesc(ContactMessage::getCreateTime);

        Page<ContactMessage> result = contactMessageDao.selectPage(page, wrapper);

        Page<CmsMessageVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long id) {
        ContactMessage message = contactMessageDao.selectById(id);
        if (message == null || message.getIsDeleted() != null && message.getIsDeleted() == 1) {
            throw new BusinessException(MessageErrorCode.MESSAGE_NOT_FOUND, "留言不存在或已删除");
        }
        if (message.getIsRead() != null && message.getIsRead() == 1) {
            return;
        }
        message.setIsRead(1);
        contactMessageDao.updateById(message);
        log.info("CMS标记留言已读: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMessage(Long id) {
        ContactMessage message = contactMessageDao.selectById(id);
        if (message == null || message.getIsDeleted() != null && message.getIsDeleted() == 1) {
            throw new BusinessException(MessageErrorCode.MESSAGE_NOT_FOUND, "留言不存在或已删除");
        }
        contactMessageDao.deleteById(id);
        log.info("CMS删除留言: id={}", id);
    }

    private CmsMessageVO toVO(ContactMessage m) {
        CmsMessageVO vo = new CmsMessageVO();
        vo.setId(m.getId());
        vo.setName(m.getName());
        vo.setEmail(m.getEmail());
        vo.setMessage(m.getMessage());
        vo.setIsRead(m.getIsRead());
        vo.setCreateTime(m.getCreateTime());
        return vo;
    }
}
