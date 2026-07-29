package com.yysj.modules.contact.service.cms;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yysj.modules.contact.dto.MessageQueryDTO;
import com.yysj.modules.contact.vo.CmsMessageVO;

/**
 * CMS留言管理服务接口
 */
public interface IMessageService {

    /**
     * 分页查询留言列表
     */
    Page<CmsMessageVO> pageMessages(MessageQueryDTO queryDTO);

    /**
     * 标记留言为已读
     * @param id 留言ID
     */
    void markAsRead(Long id);

    /**
     * 删除留言（逻辑删除，仅CMS_ADMIN可调用）
     * @param id 留言ID
     */
    void deleteMessage(Long id);
}
