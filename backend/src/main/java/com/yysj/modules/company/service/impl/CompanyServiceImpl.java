package com.yysj.modules.company.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yysj.common.BusinessException;
import com.yysj.modules.company.constant.CompanyErrorCode;
import com.yysj.modules.company.dao.CompanyInfoDao;
import com.yysj.modules.company.dto.CompanyInfoUpdateDTO;
import com.yysj.modules.company.entity.CompanyInfo;
import com.yysj.modules.company.service.ICompanyService;
import com.yysj.modules.company.vo.CmsCompanyVO;
import com.yysj.modules.company.vo.SiteCompanyVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 公司信息Service实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements ICompanyService {

    private final CompanyInfoDao companyInfoDao;

    private static final Long COMPANY_ID = 1L;

    @Override
    public CmsCompanyVO getCompanyInfo() {
        CompanyInfo company = companyInfoDao.selectById(COMPANY_ID);
        if (company == null) {
            throw new BusinessException(CompanyErrorCode.COMPANY_NOT_FOUND, "公司信息记录不存在");
        }
        return toCmsVO(company);
    }

    @Override
    public CmsCompanyVO updateCompanyInfo(CompanyInfoUpdateDTO dto, String operator) {
        CompanyInfo company = companyInfoDao.selectById(COMPANY_ID);
        if (company == null) {
            throw new BusinessException(CompanyErrorCode.COMPANY_NOT_FOUND, "公司信息记录不存在");
        }

        // 直接从DTO复制字段（companyName必填，其他可为空）
        company.setCompanyName(dto.getCompanyName());
        if (dto.getIntro() != null) {
            company.setIntro(dto.getIntro());
        }
        if (dto.getPhone() != null) {
            company.setPhone(dto.getPhone());
        }
        if (dto.getEmail() != null) {
            company.setEmail(dto.getEmail());
        }
        if (dto.getAddress() != null) {
            company.setAddress(dto.getAddress());
        }
        if (dto.getWechatQrcode() != null) {
            company.setWechatQrcode(dto.getWechatQrcode());
        }
        if (dto.getHeroImage() != null) {
            company.setHeroImage(dto.getHeroImage());
        }
        if (dto.getHeroTitle() != null) {
            company.setHeroTitle(dto.getHeroTitle());
        }
        if (dto.getHeroSubtitle() != null) {
            company.setHeroSubtitle(dto.getHeroSubtitle());
        }

        // 忽略dto中的id字段，固定为1（不重新赋值）
        // updateTime由数据库ON UPDATE CURRENT_TIMESTAMP自动管理
        companyInfoDao.updateById(company);

        log.info("CMS_OPER: 更新公司信息, operator={}", operator);

        return toCmsVO(company);
    }

    @Override
    public SiteCompanyVO getSiteCompanyInfo() {
        CompanyInfo company = companyInfoDao.selectById(COMPANY_ID);
        if (company == null) {
            // 返回空VO而非抛异常，前台可优雅降级
            return new SiteCompanyVO();
        }
        return toSiteVO(company);
    }

    private CmsCompanyVO toCmsVO(CompanyInfo company) {
        CmsCompanyVO vo = new CmsCompanyVO();
        vo.setId(company.getId());
        vo.setCompanyName(company.getCompanyName());
        vo.setIntro(company.getIntro());
        vo.setPhone(company.getPhone());
        vo.setEmail(company.getEmail());
        vo.setAddress(company.getAddress());
        vo.setWechatQrcode(company.getWechatQrcode());
        vo.setHeroImage(company.getHeroImage());
        vo.setHeroTitle(company.getHeroTitle());
        vo.setHeroSubtitle(company.getHeroSubtitle());
        vo.setUpdateTime(company.getUpdateTime());
        return vo;
    }

    private SiteCompanyVO toSiteVO(CompanyInfo company) {
        SiteCompanyVO vo = new SiteCompanyVO();
        vo.setCompanyName(company.getCompanyName());
        vo.setPhone(company.getPhone());
        vo.setEmail(company.getEmail());
        vo.setAddress(company.getAddress());
        vo.setHeroImage(company.getHeroImage());
        vo.setHeroTitle(company.getHeroTitle());
        vo.setHeroSubtitle(company.getHeroSubtitle());
        vo.setIntro(company.getIntro());
        return vo;
    }
}
