package com.yysj.modules.company.service;

import com.yysj.modules.company.dto.CompanyInfoUpdateDTO;
import com.yysj.modules.company.vo.CmsCompanyVO;
import com.yysj.modules.company.vo.SiteCompanyVO;

/**
 * 公司信息Service接口
 */
public interface ICompanyService {

    /**
     * 获取公司信息（CMS完整版，含wechatQrcode）
     */
    CmsCompanyVO getCompanyInfo();

    /**
     * 更新公司信息（CMS）
     * @param dto 更新请求
     * @param operator 操作人
     * @return 更新后的完整数据
     */
    CmsCompanyVO updateCompanyInfo(CompanyInfoUpdateDTO dto, String operator);

    /**
     * 获取公司信息（前台公开版，不含wechatQrcode）
     */
    SiteCompanyVO getSiteCompanyInfo();
}
