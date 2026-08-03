package com.yysj.modules.partner.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yysj.common.BusinessException;
import com.yysj.modules.partner.constant.PartnerErrorCode;
import com.yysj.modules.partner.dao.PartnerDao;
import com.yysj.modules.partner.dto.PartnerCreateDTO;
import com.yysj.modules.partner.dto.PartnerUpdateDTO;
import com.yysj.modules.partner.entity.Partner;
import com.yysj.modules.partner.service.IPartnerService;
import com.yysj.modules.partner.vo.CmsPartnerDetailVO;
import com.yysj.modules.partner.vo.SitePartnerVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 合作伙伴服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PartnerServiceImpl implements IPartnerService {

    private final PartnerDao partnerDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CmsPartnerDetailVO createPartner(PartnerCreateDTO dto, String operatorUsername) {
        // 校验 name 唯一性
        if (partnerDao.selectCountByName(dto.getName()) > 0) {
            throw new BusinessException(PartnerErrorCode.PARTNER_NAME_DUPLICATED, "合作伙伴名称已存在");
        }

        Partner partner = new Partner();
        partner.setName(dto.getName());
        partner.setLogoUrl(dto.getLogoUrl());
        partner.setWebsite(dto.getWebsite());
        partner.setSort(dto.getSort() != null ? dto.getSort() : 0);
        partner.setCreateBy(operatorUsername);
        partner.setUpdateBy(operatorUsername);
        partnerDao.insert(partner);

        log.info("CMS新建合作伙伴: id={}, name={}, operator={}", partner.getId(), partner.getName(), operatorUsername);
        return toCmsDetailVO(partner);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CmsPartnerDetailVO updatePartner(Long id, PartnerUpdateDTO dto, String operatorUsername) {
        Partner partner = partnerDao.selectById(id);
        if (partner == null || partner.getIsDeleted() != null && partner.getIsDeleted() == 1) {
            throw new BusinessException(PartnerErrorCode.PARTNER_NOT_FOUND, "合作伙伴不存在");
        }

        partner.setLogoUrl(dto.getLogoUrl());
        partner.setWebsite(dto.getWebsite());
        if (dto.getSort() != null) {
            partner.setSort(dto.getSort());
        }
        partner.setUpdateBy(operatorUsername);
        partnerDao.updateById(partner);

        log.info("CMS更新合作伙伴: id={}, operator={}", id, operatorUsername);
        return toCmsDetailVO(partner);
    }

    @Override
    @PreAuthorize("hasAuthority('ROLE_CMS_ADMIN')")
    @Transactional(rollbackFor = Exception.class)
    public void deletePartner(Long id) {
        Partner partner = partnerDao.selectById(id);
        if (partner == null || partner.getIsDeleted() != null && partner.getIsDeleted() == 1) {
            throw new BusinessException(PartnerErrorCode.PARTNER_NOT_FOUND, "合作伙伴不存在");
        }
        partnerDao.deleteById(id);
        log.info("CMS删除合作伙伴: id={}", id);
    }

    @Override
    public CmsPartnerDetailVO getPartnerDetail(Long id) {
        Partner partner = partnerDao.selectById(id);
        if (partner == null || partner.getIsDeleted() != null && partner.getIsDeleted() == 1) {
            throw new BusinessException(PartnerErrorCode.PARTNER_NOT_FOUND, "合作伙伴不存在");
        }
        return toCmsDetailVO(partner);
    }

    @Override
    public Page<CmsPartnerDetailVO> pagePartners(String name, Integer pageNum, Integer pageSize) {
        Page<Partner> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Partner> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Partner::getIsDeleted, 0);
        if (StringUtils.hasText(name)) {
            wrapper.like(Partner::getName, name);
        }
        wrapper.orderByDesc(Partner::getSort).orderByDesc(Partner::getCreateTime);

        Page<Partner> result = partnerDao.selectPage(page, wrapper);

        Page<CmsPartnerDetailVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toCmsDetailVO).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public List<SitePartnerVO> listSitePartners() {
        LambdaQueryWrapper<Partner> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Partner::getIsDeleted, 0)
               .orderByDesc(Partner::getSort)
               .orderByDesc(Partner::getCreateTime)
               .last("LIMIT 20");
        return partnerDao.selectList(wrapper)
                .stream()
                .map(this::toSiteVO)
                .collect(Collectors.toList());
    }

    private CmsPartnerDetailVO toCmsDetailVO(Partner p) {
        CmsPartnerDetailVO vo = new CmsPartnerDetailVO();
        vo.setId(p.getId());
        vo.setName(p.getName());
        vo.setLogoUrl(p.getLogoUrl());
        vo.setWebsite(p.getWebsite());
        vo.setSort(p.getSort());
        vo.setCreateBy(p.getCreateBy());
        vo.setCreateTime(p.getCreateTime());
        vo.setUpdateBy(p.getUpdateBy());
        vo.setUpdateTime(p.getUpdateTime());
        return vo;
    }

    private SitePartnerVO toSiteVO(Partner p) {
        SitePartnerVO vo = new SitePartnerVO();
        vo.setId(p.getId());
        vo.setName(p.getName());
        vo.setLogoUrl(p.getLogoUrl());
        vo.setWebsite(p.getWebsite());
        return vo;
    }
}
