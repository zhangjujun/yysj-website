package com.yysj.modules.portfolio.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yysj.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 作品实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_portfolio")
public class Portfolio extends BaseEntity {

    /** 作品名称 */
    private String title;

    /** 分类: album-画册设计, rollup-易拉宝设计 */
    private String category;

    /** 封面图URL */
    private String coverImage;

    /** 封面图缩略图URL (FEAT-001异步生成) */
    private String coverImageThumb;

    /** 封面图中图URL (FEAT-001异步生成) */
    private String coverImageMedium;

    /** 作品简介 */
    private String brief;

    /** 设计说明 */
    private String description;

    /** 状态: 0-草稿, 1-已发布 */
    private Integer status;

    /** 是否精选: 0-否, 1-是 */
    private Integer isFeatured;

    /** 排序权重 */
    private Integer sort;

    /** 发布时间 */
    private LocalDateTime publishTime;

    /** 浏览次数 */
    private Integer viewCount;

    /** 创建人 */
    private Long creator;

    /** 更新人 */
    private Long updater;

    /** 逻辑删除: 0-正常, 1-已删除 */
    private Integer isDeleted;
}
