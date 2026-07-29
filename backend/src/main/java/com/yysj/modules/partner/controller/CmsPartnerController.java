package com.yysj.modules.partner.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yysj.common.Result;
import com.yysj.config.JwtConfig;
import com.yysj.modules.cmsuser.entity.CmsUser;
import com.yysj.modules.cmsuser.service.CmsUserService;
import com.yysj.modules.partner.dto.PartnerCreateDTO;
import com.yysj.modules.partner.dto.PartnerUpdateDTO;
import com.yysj.modules.partner.service.IPartnerService;
import com.yysj.modules.partner.vo.CmsPartnerDetailVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * CMS合作伙伴管理接口
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/cms/partners")
@RequiredArgsConstructor
public class CmsPartnerController {

    private final IPartnerService partnerService;
    private final JwtConfig jwtConfig;
    private final CmsUserService cmsUserService;

    /**
     * 合作伙伴列表（分页 + 搜索）
     */
    @GetMapping
    public Result<Page<CmsPartnerDetailVO>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name
    ) {
        Page<CmsPartnerDetailVO> page = partnerService.pagePartners(name, pageNum, pageSize);
        return Result.ok(page);
    }

    /**
     * 合作伙伴详情
     */
    @GetMapping("/{id}")
    public Result<CmsPartnerDetailVO> detail(@PathVariable Long id) {
        return Result.ok(partnerService.getPartnerDetail(id));
    }

    /**
     * 新建合作伙伴
     */
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_CMS_EDITOR', 'ROLE_CMS_ADMIN')")
    public Result<CmsPartnerDetailVO> create(@Valid @RequestBody PartnerCreateDTO dto) {
        String username = getCurrentUsername();
        CmsPartnerDetailVO result = partnerService.createPartner(dto, username);
        log.info("CMS_OPER: 新建合作伙伴, name={}, operator={}", dto.getName(), username);
        return Result.ok(result);
    }

    /**
     * 编辑合作伙伴
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_CMS_EDITOR', 'ROLE_CMS_ADMIN')")
    public Result<CmsPartnerDetailVO> update(@PathVariable Long id,
                                               @Valid @RequestBody PartnerUpdateDTO dto) {
        String username = getCurrentUsername();
        CmsPartnerDetailVO result = partnerService.updatePartner(id, dto, username);
        log.info("CMS_OPER: 编辑合作伙伴, id={}, operator={}", id, username);
        return Result.ok(result);
    }

    /**
     * 删除合作伙伴（仅CMS_ADMIN可操作）
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_CMS_ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        String username = getCurrentUsername();
        partnerService.deletePartner(id);
        log.info("CMS_OPER: 删除合作伙伴, id={}, operator={}", id, username);
        return Result.ok(null);
    }

    /**
     * 从JWT获取当前用户名
     */
    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getCredentials() != null) {
            String token = auth.getCredentials().toString();
            return jwtConfig.getUsernameFromToken(token);
        }
        return null;
    }
}
