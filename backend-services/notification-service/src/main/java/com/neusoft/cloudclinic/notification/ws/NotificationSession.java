package com.neusoft.cloudclinic.notification.ws;

import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import java.util.LinkedHashSet;
import java.util.Set;
import org.springframework.web.socket.WebSocketSession;

public record NotificationSession(
        WebSocketSession session,
        CurrentUserInfo user,
        Set<String> topics) {

    static NotificationSession from(WebSocketSession session, CurrentUserInfo user) {
        Set<String> topics = new LinkedHashSet<>();
        topics.add("user:" + user.getAccountId());
        user.getRoles().forEach(role -> topics.add("role:" + role));
        if (user.getDepartmentId() != null) {
            topics.add("department:" + user.getDepartmentId());
        }
        return new NotificationSession(session, user, topics);
    }
}
