package com.literature.literature_platform.service;

import com.literature.literature_platform.dto.PageResult;
import com.literature.literature_platform.dto.ReportCreateDTO;
import com.literature.literature_platform.dto.ReportHandleDTO;
import com.literature.literature_platform.dto.ReportVO;

/**
 * 举报服务
 */
public interface ReportService {

    /**
     * 提交举报
     *
     * @param dto      举报内容
     * @param userId   举报人 ID
     * @param username 举报人用户名
     */
    void submitReport(ReportCreateDTO dto, Long userId, String username);

    /**
     * 查询当前用户是否已举报过该作品（用于前端把按钮置为「已举报」）
     */
    boolean isReported(Long articleId, Long userId);

    /**
     * 管理端分页查询举报列表
     */
    PageResult<ReportVO> listAdmin(Integer status, String keyword, Integer pageNum, Integer pageSize);

    /**
     * 处理举报
     *
     * @param reportId    举报单 ID
     * @param dto         approved=true 属实下架；false 不属实驳回
     * @param handlerId   处理人 ID
     * @param handlerName 处理人用户名
     * @return 处理结果说明（给前端提示用）
     */
    String handle(Long reportId, ReportHandleDTO dto, Long handlerId, String handlerName);

    /**
     * 待处理举报数（后台角标）
     */
    int countPending();

    /**
     * 举报类型码转中文
     */
    String reasonText(String reasonType);
}
