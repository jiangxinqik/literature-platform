package com.literature.literature_platform.controller;

import com.literature.literature_platform.dto.PageResult;
import com.literature.literature_platform.entity.Notification;
import com.literature.literature_platform.service.NotificationService;
import com.literature.literature_platform.util.JwtUtil;
import com.literature.literature_platform.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 🆕 获取当前用户ID（未登录返回 null）
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                return jwtUtil.getUserId(token);
            }
        } catch (Exception e) {
            System.out.println("获取用户ID失败");
        }
        return null;
    }

    /**
     * 🆕 获取消息列表（分页，返回 PageResult）
     * 必须登录，且 userId 只能查询本人消息
     */
    @GetMapping("/list")
    public Result<PageResult<Notification>> getNotifications(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {
        Long currentUserId = getCurrentUserId(request);
        if (currentUserId == null) {
            return Result.fail(401, "请先登录");
        }
        if (!currentUserId.equals(userId)) {
            return Result.fail(403, "只能查看自己的消息");
        }
        PageResult<Notification> result = notificationService.getNotificationsByPage(userId, page, size);
        return Result.success(result);
    }

    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread/count")
    public Result<Integer> getUnreadCount(@RequestParam Long userId, HttpServletRequest request) {
        Long currentUserId = getCurrentUserId(request);
        if (currentUserId == null) {
            return Result.fail(401, "请先登录");
        }
        if (!currentUserId.equals(userId)) {
            return Result.fail(403, "只能查看自己的消息");
        }
        int count = notificationService.getUnreadCount(userId);
        return Result.success(count);
    }

    /**
     * 标记消息为已读
     */
    @PutMapping("/read/{id}")
    public Result<String> markAsRead(@PathVariable Long id, @RequestParam Long userId, HttpServletRequest request) {
        Long currentUserId = getCurrentUserId(request);
        if (currentUserId == null) {
            return Result.fail(401, "请先登录");
        }
        if (!currentUserId.equals(userId)) {
            return Result.fail(403, "只能操作自己的消息");
        }
        notificationService.markAsRead(id, userId);
        return Result.success("已标记为已读");
    }

    /**
     * 标记所有消息为已读
     */
    @PutMapping("/read/all")
    public Result<String> markAllAsRead(@RequestParam Long userId, HttpServletRequest request) {
        Long currentUserId = getCurrentUserId(request);
        if (currentUserId == null) {
            return Result.fail(401, "请先登录");
        }
        if (!currentUserId.equals(userId)) {
            return Result.fail(403, "只能操作自己的消息");
        }
        notificationService.markAllAsRead(userId);
        return Result.success("已全部标记为已读");
    }

    /**
     * 删除消息
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> deleteNotification(@PathVariable Long id, @RequestParam Long userId, HttpServletRequest request) {
        Long currentUserId = getCurrentUserId(request);
        if (currentUserId == null) {
            return Result.fail(401, "请先登录");
        }
        if (!currentUserId.equals(userId)) {
            return Result.fail(403, "只能操作自己的消息");
        }
        notificationService.deleteNotification(id, userId);
        return Result.success("删除成功");
    }
}