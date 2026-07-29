package com.yysj.modules.partner.controller;

import com.yysj.common.Result;
import com.yysj.modules.partner.service.IPartnerService;
import com.yysj.modules.partner.vo.SitePartnerVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 前台合作伙伴公开接口
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/partners")
@RequiredArgsConstructor
public class SitePartnerController {

    private final IPartnerService partnerService;

    /**
     * 获取合作伙伴列表（公开，无需认证）
     * 返回 is_deleted=0 的记录，按 sort DESC + createTime DESC 排序
     */
    @GetMapping
    public Result<List<SitePartnerVO>> list() {
        return Result.ok(partnerService.listSitePartners());
    }
}
