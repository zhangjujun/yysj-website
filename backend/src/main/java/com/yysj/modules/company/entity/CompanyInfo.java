package com.yysj.modules.company.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 公司信息实体
 * 单行配置表，id=1固定
 */
@Data
@TableName("t_company_info")
public class CompanyInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键（固定为1） */
    @TableId(type = IdType.INPUT)
    private Long id;

    /** 公司名称 */
    private String companyName;

    /** 公司简介 */
    private String intro;

    /** 联系电话 */
    private String phone;

    /** 联系邮箱 */
    private String email;

    /** 公司地址 */
    private String address;

    /** 微信二维码URL */
    private String wechatQrcode;

    /** Hero背景图URL */
    private String heroImage;

    /** Hero标题 */
    private String heroTitle;

    /** Hero副标题 */
    private String heroSubtitle;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
