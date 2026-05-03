package com.subtrack.notification;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.subtrack.common.api.PageResponse;
import com.subtrack.common.exception.BusinessException;
import com.subtrack.common.exception.ErrorCode;
import com.subtrack.common.security.UserContext;
import com.subtrack.common.util.TimeUtil;
import com.subtrack.notification.enums.ReadStatus;
import com.subtrack.notification.vo.NotificationVo;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationMapper notificationMapper;

    public void createUnique(Long userId, String type, String targetType, Long targetId, String title, String content, LocalDate remindDate) {
        NotificationRecord n = new NotificationRecord();
        n.setUserId(userId);
        n.setType(type);
        n.setTargetType(targetType);
        n.setTargetId(targetId);
        n.setTitle(title);
        n.setContent(content);
        n.setReadStatus(ReadStatus.UNREAD.name());
        n.setSendStatus("SENT");
        n.setRemindDate(remindDate);
        n.setCreatedAt(TimeUtil.now());
        n.setUpdatedAt(TimeUtil.now());
        n.setDeleted(0);
        try {
            notificationMapper.insert(n);
        } catch (DuplicateKeyException ignored) {
        }
    }

    public PageResponse<NotificationVo> page(long pageNo, long pageSize) {
        Page<NotificationRecord> page = notificationMapper.selectPage(Page.of(pageNo, pageSize), new LambdaQueryWrapper<NotificationRecord>()
            .eq(NotificationRecord::getUserId, UserContext.userId())
            .eq(NotificationRecord::getDeleted, 0)
            .orderByDesc(NotificationRecord::getCreatedAt));
        return new PageResponse<>(pageNo, pageSize, page.getTotal(), page.getRecords().stream().map(this::toVo).toList());
    }

    public long unreadCount() {
        return notificationMapper.selectCount(new LambdaQueryWrapper<NotificationRecord>()
            .eq(NotificationRecord::getUserId, UserContext.userId())
            .eq(NotificationRecord::getReadStatus, ReadStatus.UNREAD.name())
            .eq(NotificationRecord::getDeleted, 0));
    }

    public void markRead(Long id) {
        NotificationRecord n = notificationMapper.selectById(id);
        if (n == null || n.getDeleted() == 1 || !n.getUserId().equals(UserContext.userId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "Notification not found");
        }
        n.setReadStatus(ReadStatus.READ.name());
        n.setUpdatedAt(TimeUtil.now());
        notificationMapper.updateById(n);
    }

    public void markAllRead() {
        notificationMapper.selectList(new LambdaQueryWrapper<NotificationRecord>()
            .eq(NotificationRecord::getUserId, UserContext.userId())
            .eq(NotificationRecord::getReadStatus, ReadStatus.UNREAD.name())
            .eq(NotificationRecord::getDeleted, 0)).forEach(n -> {
                n.setReadStatus(ReadStatus.READ.name());
                n.setUpdatedAt(TimeUtil.now());
                notificationMapper.updateById(n);
            });
    }

    private NotificationVo toVo(NotificationRecord n) {
        return new NotificationVo(n.getId(), n.getType(), n.getTitle(), n.getContent(), n.getReadStatus(), n.getRemindDate());
    }
}
