package com.yysj.modules.site.service;

import com.yysj.modules.site.vo.SiteHomeVO;

/**
 * 首页聚合 Service 接口
 */
public interface SiteHomeService {

    /**
     * 获取首页聚合数据
     * @return 首页 VO
     */
    SiteHomeVO getHomeData();
}
