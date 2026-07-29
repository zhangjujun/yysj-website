package com.yysj.modules.partner.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yysj.modules.partner.dto.PartnerCreateDTO;
import com.yysj.modules.partner.dto.PartnerUpdateDTO;
import com.yysj.modules.partner.vo.CmsPartnerDetailVO;
import com.yysj.modules.partner.vo.SitePartnerVO;

import java.util.List;

/**
 * 合作伙伴服务接口
 */
public interface IPartnerService {

    /**
     * 新建合作伙伴
     * @param dto 新建参数
     * @param operatorUsername 操作人用户名（从JWT获取）
     * @return 创建后的详情
     */
    CmsPartnerDetailVO createPartner(PartnerCreateDTO dto, String operatorUsername);

    /**
     * 编辑合作伙伴
     * @param id 合作伙伴ID
     * @param dto 编辑参数
     * @param operatorUsername 操作人用户名
     * @return 更新后的详情
     */
    CmsPartnerDetailVO updatePartner(Long id, PartnerUpdateDTO dto, String operatorUsername);

    /**
     * 删除合作伙伴（逻辑删除，仅CMS_ADMIN可操作）
     * @param id 合作伙伴ID
     */
    void deletePartner(Long id);

    /**
     * 获取合作伙伴详情
     * @param id 合作伙伴ID
     * @return 详情VO
     */
    CmsPartnerDetailVO getPartnerDetail(Long id);

    /**
     * CMS分页查询合作伙伴列表
     * @param name 名称关键词（模糊搜索，可为null）
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    Page<CmsPartnerDetailVO> pagePartners(String name, Integer pageNum, Integer pageSize);

    /**
     * 前台获取合作伙伴列表（公开，无需认证）
     * @return 合作伙伴列表
     */
    List<SitePartnerVO> listSitePartners();
}
