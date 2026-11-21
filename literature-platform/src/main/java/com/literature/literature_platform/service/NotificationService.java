package com.literature.literature_platform.service;

import com.literature.literature_platform.dto.PageResult;
import com.literature.literature_platform.entity.Notification;

import java.util.List;

public interface NotificationService {

    /**
     * 发送系统通知
     */
    void sendSystemNotification(Long userId, String title, String content);

    /**
     * 发送评论通知（有人评论了你的作品）
     */
    void sendCommentNotification(Long authorId, Long articleId, String articleTitle,
                                 Long commentUserId, String commentUserName, String commentContent);

    /**
     * 发送回复通知（有人回复了你的评论）
     */
    void sendReplyNotification(Long targetUserId, Long commentId,
                               Long replyUserId, String replyUserName, String replyContent);

    /**
     * 发送点赞通知
     */
    void sendLikeNotification(Long authorId, Long articleId, String articleTitle,
                              Long likeUserId, String likeUserName);

    /**
     * 发送收藏通知
     */
    void sendCollectNotification(Long authorId, Long articleId, String articleTitle,
                                 Long collectUserId, String collectUserName);

    /**
     * 获取某用户的消息列表
     */
    List<Notification> getNotifications(Long userId);

    /**
     * 🆕 分页获取某用户的消息（返回 PageResult，含 total）
     */
    PageResult<Notification> getNotificationsByPage(Long userId, int page, int size);

    /**
     * 获取未读消息数量
     */
    int getUnreadCount(Long userId);

    /**
     * 标记为已读
     */
    void markAsRead(Long notificationId, Long userId);

    /**
     * 标记所有为已读
     */
    void markAllAsRead(Long userId);

    /**
     * 删除消息
     */
    void deleteNotification(Long notificationId, Long userId);

    /**
     * 🆕 发送审核结果通知（打回/下架）
     */
    void sendAuditNotification(Long userId, Long articleId, String articleTitle, String reason);
}