package com.literature.literature_platform.service.impl;

import com.literature.literature_platform.dto.PageResult;
import com.literature.literature_platform.entity.Notification;
import com.literature.literature_platform.mapper.NotificationMapper;
import com.literature.literature_platform.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    public void sendSystemNotification(Long userId, String title, String content) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType("SYSTEM");
        notification.setTitle(title);
        notification.setContent(content);
        notification.setIsRead(0);
        notificationMapper.insert(notification);
    }

    @Override
    public void sendCommentNotification(Long authorId, Long articleId, String articleTitle,
                                        Long commentUserId, String commentUserName, String commentContent) {
        String title = "有人评论了你的作品";
        String msg = commentUserName + " 评论了你的作品《" + articleTitle + "》：" + commentContent;
        Notification notification = new Notification();
        notification.setUserId(authorId);
        notification.setType("COMMENT");
        notification.setTitle(title);
        notification.setContent(msg);
        notification.setSourceId(articleId);
        notification.setSourceUserId(commentUserId);
        notification.setSourceUserName(commentUserName);
        notification.setIsRead(0);
        notificationMapper.insert(notification);
    }

    @Override
    public void sendReplyNotification(Long targetUserId, Long commentId,
                                      Long replyUserId, String replyUserName, String replyContent) {
        String title = "有人回复了你的评论";
        String msg = replyUserName + " 回复了你的评论：" + replyContent;
        Notification notification = new Notification();
        notification.setUserId(targetUserId);
        notification.setType("REPLY");
        notification.setTitle(title);
        notification.setContent(msg);
        notification.setSourceId(commentId);
        notification.setSourceUserId(replyUserId);
        notification.setSourceUserName(replyUserName);
        notification.setIsRead(0);
        notificationMapper.insert(notification);
    }

    @Override
    public void sendLikeNotification(Long authorId, Long articleId, String articleTitle,
                                     Long likeUserId, String likeUserName) {
        String title = "有人点赞了你的作品";
        String msg = likeUserName + " 点赞了你的作品《" + articleTitle + "》";
        Notification notification = new Notification();
        notification.setUserId(authorId);
        notification.setType("LIKE");
        notification.setTitle(title);
        notification.setContent(msg);
        notification.setSourceId(articleId);
        notification.setSourceUserId(likeUserId);
        notification.setSourceUserName(likeUserName);
        notification.setIsRead(0);
        notificationMapper.insert(notification);
    }

    @Override
    public void sendCollectNotification(Long authorId, Long articleId, String articleTitle,
                                        Long collectUserId, String collectUserName) {
        String title = "有人收藏了你的作品";
        String msg = collectUserName + " 收藏了你的作品《" + articleTitle + "》";
        Notification notification = new Notification();
        notification.setUserId(authorId);
        notification.setType("COLLECT");
        notification.setTitle(title);
        notification.setContent(msg);
        notification.setSourceId(articleId);
        notification.setSourceUserId(collectUserId);
        notification.setSourceUserName(collectUserName);
        notification.setIsRead(0);
        notificationMapper.insert(notification);
    }

    @Override
    public List<Notification> getNotifications(Long userId) {
        return notificationMapper.findByUserId(userId);
    }

    @Override
    public PageResult<Notification> getNotificationsByPage(Long userId, int page, int size) {
        int offset = (page - 1) * size;
        List<Notification> list = notificationMapper.findByPage(userId, offset, size);
        Long total = (long) notificationMapper.countByUserId(userId); // 🆕 转为 Long
        return new PageResult<>(total, page, size, list);
    }

    @Override
    public int getUnreadCount(Long userId) {
        return notificationMapper.countUnread(userId);
    }

    @Override
    public void markAsRead(Long notificationId, Long userId) {
        notificationMapper.markAsRead(notificationId, userId);
    }

    @Override
    public void markAllAsRead(Long userId) {
        notificationMapper.markAllAsRead(userId);
    }

    @Override
    public void deleteNotification(Long notificationId, Long userId) {
        notificationMapper.deleteById(notificationId, userId);
    }

    @Override
    public void sendAuditNotification(Long userId, Long articleId, String articleTitle, String reason) {
        String title = "作品审核未通过";
        String msg = "您的作品《" + articleTitle + "》未通过审核。原因：" + (reason != null && !reason.isEmpty() ? reason : "无具体原因") + "。请修改后重新发布。";
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType("SYSTEM");
        notification.setTitle(title);
        notification.setContent(msg);
        notification.setSourceId(articleId);
        notification.setIsRead(0);
        notificationMapper.insert(notification);
    }
}