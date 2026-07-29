package com.yysj.modules.company.controller;

import com.yysj.common.Result;
import com.yysj.config.JwtConfig;
import com.yysj.modules.company.dto.CompanyInfoUpdateDTO;
import com.yysj.modules.company.service.ICompanyService;
import com.yysj.modules.company.vo.CmsCompanyVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * CMS公司信息管理接口
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/cms/company")
@RequiredArgsConstructor
public class CmsCompanyController {

    private final ICompanyService companyService;
    private final JwtConfig jwtConfig;

    /**
     * 获取公司信息（完整，含wechatQrcode）
     */
    @GetMapping
    public Result<CmsCompanyVO> getCompanyInfo() {
        return Result.ok(companyService.getCompanyInfo());
    }

    /**
     * 更新公司信息
     */
    @PutMapping
    public Result<CmsCompanyVO> updateCompanyInfo(@Valid @RequestBody CompanyInfoUpdateDTO dto) {
        String username = getCurrentUsername();
        CmsCompanyVO result = companyService.updateCompanyInfo(dto, username);
        return Result.ok(result);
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
