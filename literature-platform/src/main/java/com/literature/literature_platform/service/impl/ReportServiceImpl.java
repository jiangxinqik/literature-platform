package com.literature.literature_platform.service.impl;

import com.literature.literature_platform.constant.BizCode;
import com.literature.literature_platform.exception.BusinessException;
import com.literature.literature_platform.dto.PageResult;
import com.literature.literature_platform.dto.ReportCreateDTO;
import com.literature.literature_platform.dto.ReportHandleDTO;
import com.literature.literature_platform.dto.ReportVO;
import com.literature.literature_platform.entity.Article;
import com.literature.literature_platform.entity.Report;
import com.literature.literature_platform.enums.ArticleStatusEnum;
import com.literature.literature_platform.enums.ReportStatusEnum;
import com.literature.literature_platform.mapper.ArticleMapper;
import com.literature.literature_platform.mapper.ReportMapper;
import com.literature.literature_platform.service.NotificationService;
import com.literature.literature_platform.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 举报服务实现
 *
 * <p>核心设计：**举报不下架，举报「属实」才下架**。
 * 举报单本身不改作品状态，审核员核实后调用与「违规下架」完全相同的逻辑
 * （status=4 + withdraw_type=AUDITOR + reject_reason + 通知作者），
 * 这样状态机不需要新增枚举值，作者收到的是同一条「作品被下架」的通知。</p>
 */
@Service
public class ReportServiceImpl implements ReportService {

    /** 举报类型码 → 中文，同时也是合法值白名单 */
    private static final Map<String, String> REASON_TEXT = new LinkedHashMap<>();

    static {
        REASON_TEXT.put("AD", "垃圾广告");
        REASON_TEXT.put("PORN", "色情低俗");
        REASON_TEXT.put("COPYRIGHT", "侵权抄袭");
        REASON_TEXT.put("ILLEGAL", "违法违规");
        REASON_TEXT.put("OTHER", "其他");
    }

    @Autowired
    private ReportMapper reportMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private NotificationService notificationService;

    @Override
    @Transactional
    public void submitReport(ReportCreateDTO dto, Long userId, String username) {
        if (dto == null || dto.getArticleId() == null) {
            throw new BusinessException(400, "作品ID不能为空");
        }
        String reasonType = dto.getReasonType();
        if (reasonType == null || !REASON_TEXT.containsKey(reasonType)) {
            throw new BusinessException(400, "请选择举报类型");
        }
        String detail = dto.getReasonDetail() == null ? null : dto.getReasonDetail().trim();
        if (detail != null && detail.isEmpty()) {
            detail = null;
        }
        if (detail != null && detail.length() > 500) {
            throw new BusinessException(400, "补充说明不能超过 500 字");
        }

        Article article = articleMapper.findById(dto.getArticleId());
        if (article == null || (article.getDeleted() != null && article.getDeleted() == 1)) {
            throw new BusinessException(404, "作品不存在或已被删除");
        }
        if (article.getAuthorId() != null && article.getAuthorId().equals(userId)) {
            throw new BusinessException(400, "不能举报自己的作品");
        }
        // 只有正在展示（已发布）的作品才谈得上被举报
        if (article.getStatus() == null || article.getStatus() != ArticleStatusEnum.PUBLISHED.getCode()) {
            throw new BusinessException(400, "该作品当前不在展示中，无需举报");
        }
        if (reportMapper.countByArticleAndReporter(dto.getArticleId(), userId) > 0) {
            // 独立业务码 4091（G2）：前端据此把举报按钮置为「已举报」，不再比对中文文案
            throw new BusinessException(BizCode.REPORT_DUPLICATE, "你已经举报过这篇作品，请等待处理结果");
        }

        Report report = new Report();
        report.setArticleId(dto.getArticleId());
        report.setReporterId(userId);
        report.setReporterName(username);
        report.setReasonType(reasonType);
        report.setReasonDetail(detail);
        report.setStatus(0);
        reportMapper.insert(report);
    }

    @Override
    public boolean isReported(Long articleId, Long userId) {
        if (articleId == null || userId == null) {
            return false;
        }
        return reportMapper.countByArticleAndReporter(articleId, userId) > 0;
    }

    @Override
    public PageResult<ReportVO> listAdmin(Integer status, String keyword, Integer pageNum, Integer pageSize) {
        // 空串转 null，避免 SQL 里出现 LIKE '%%' 还要额外判空
        String kw = (keyword == null || keyword.trim().isEmpty()) ? null : keyword.trim();
        int page = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int size = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        int offset = (page - 1) * size;

        List<ReportVO> list = reportMapper.findAdminList(status, kw, offset, size);
        long total = reportMapper.countAdminList(status, kw);

        for (ReportVO vo : list) {
            vo.setReasonText(reasonText(vo.getReasonType()));
            vo.setStatusText(statusText(vo.getStatus()));
            vo.setArticleStatusText(ArticleStatusEnum.getDescByCode(vo.getArticleStatus()));
        }
        return new PageResult<>(total, page, size, list);
    }

    @Override
    @Transactional
    public String handle(Long reportId, ReportHandleDTO dto, Long handlerId, String handlerName) {
        Report report = reportMapper.findById(reportId);
        if (report == null) {
            throw new BusinessException(404, "举报记录不存在");
        }
        if (report.getStatus() != null
                && !ReportStatusEnum.PENDING.getCode().equals(report.getStatus())) {
            throw new BusinessException(409, "该举报已处理，请勿重复操作");
        }

        boolean approved = dto != null && Boolean.TRUE.equals(dto.getApproved());
        String remark = (dto == null || dto.getRemark() == null) ? "" : dto.getRemark().trim();

        if (approved) {
            Article article = articleMapper.findById(report.getArticleId());
            if (article == null) {
                throw new BusinessException(404, "被举报作品不存在，无法下架");
            }
            // 与「违规下架」完全一致的处置：status=4 待编辑 + withdraw_type=AUDITOR + 原因
            String reason = remark.isEmpty()
                    ? "经举报核实，作品存在违规内容（" + reasonText(report.getReasonType()) + "）"
                    : remark;
            articleMapper.updateStatus(article.getId(), ArticleStatusEnum.PENDING_EDIT.getCode());
            articleMapper.updateWithdrawType(article.getId(), "AUDITOR");
            articleMapper.updateRejectReason(article.getId(), reason);
            notificationService.sendAuditNotification(
                    article.getAuthorId(), article.getId(), article.getTitle(), reason);
        }

        int rows = reportMapper.updateHandle(reportId,
                approved ? ReportStatusEnum.CONFIRMED.getCode() : ReportStatusEnum.REJECTED.getCode(),
                remark.isEmpty() ? null : remark, handlerId, handlerName, LocalDateTime.now());
        if (rows == 0) {
            throw new BusinessException(409, "该举报已处理，请勿重复操作");
        }

        // 告知举报人处理结果（属实/不属实都给回音，避免举报石沉大海）
        String title = approved ? "举报已处理：作品已下架" : "举报已处理：未认定违规";
        String content = approved
                ? "你举报的作品已核实存在「" + reasonText(report.getReasonType()) + "」问题，已做下架处理。感谢你的监督。"
                : "你举报的作品经核实未发现违规内容，本次举报不成立。感谢你的反馈。";
        notificationService.sendSystemNotification(report.getReporterId(), title, content);

        return approved ? "已核实属实，作品已下架并通知作者" : "已驳回该举报";
    }

    @Override
    public int countPending() {
        return reportMapper.countPending();
    }

    @Override
    public String reasonText(String reasonType) {
        String text = REASON_TEXT.get(reasonType);
        return text == null ? "其他" : text;
    }

    /**
     * 举报单状态文案：统一走 {@link ReportStatusEnum}，不再在这里手写 switch。
     * 未知码（含 null）兜底为「待处理」，与原逻辑一致。
     */
    private String statusText(Integer status) {
        String desc = ReportStatusEnum.getDescByCode(status);
        return desc != null ? desc : "待处理";
    }
}
