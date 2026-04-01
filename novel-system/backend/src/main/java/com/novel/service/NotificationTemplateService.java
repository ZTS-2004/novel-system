package com.novel.service;

import com.novel.common.enums.NotificationTemplateEnum;
import com.novel.common.enums.NotificationTypeEnum;
import com.novel.entity.Notification;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class NotificationTemplateService {

    public String buildNotificationContent(NotificationTypeEnum typeEnum, Map<String, Object> params) {
        String content = typeEnum.getDescription() + "：";
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            content += entry.getKey() + "=" + entry.getValue() + "; ";
        }
        return content.trim();
    }

    public Notification buildNotification(Long userId, String type, String subType,
                                          Map<String, Object> params,
                                          Long relatedId, Long novelId, Long chapterId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setRelatedId(relatedId);
        notification.setRelatedType(type);
        notification.setNovelId(novelId);
        notification.setChapterId(chapterId);

        NotificationTypeEnum typeEnum = NotificationTypeEnum.fromCode(type);
        if (typeEnum != null) {
            notification.setJumpPath(typeEnum.getJumpPath(relatedId, novelId, chapterId));
        }

        String title = subType != null ? subType : (typeEnum != null ? typeEnum.getDescription() : type);
        notification.setTitle(title);

        String content = buildNotificationContent(typeEnum, params);
        notification.setContent(content);

        return notification;
    }

    public Map<String, Object> buildParams(Object... keyValues) {
        Map<String, Object> params = new HashMap<>();
        if (keyValues != null) {
            for (int i = 0; i < keyValues.length - 1; i += 2) {
                params.put(keyValues[i].toString(), keyValues[i + 1]);
            }
        }
        return params;
    }

    public String generateJumpPath(Notification notification) {
        NotificationTypeEnum typeEnum = NotificationTypeEnum.fromCode(notification.getType());
        if (typeEnum == null) {
            return "/user/notifications";
        }

        Long relatedId = notification.getRelatedId();
        Long novelId = notification.getNovelId();
        Long chapterId = notification.getChapterId();

        return typeEnum.getJumpPath(relatedId, novelId, chapterId);
    }
}