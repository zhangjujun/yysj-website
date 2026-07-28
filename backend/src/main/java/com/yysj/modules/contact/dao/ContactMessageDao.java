package com.yysj.modules.contact.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yysj.modules.contact.entity.ContactMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * 联系留言Mapper
 */
@Mapper
public interface ContactMessageDao extends BaseMapper<ContactMessage> {
}
