package com.notifications.dispatchers;

import com.notifications.domain.Notification;
import com.notifications.domain.enums.NotificationChannel;

public interface NotificationDispatcher {
    /**
     * Identifica que canal implementa cada despachador
     * */
    NotificationChannel getChannel();
    /**
     * Realiza el envío de una notificación.
     *
     * @param notification notificación a envíar
     * */
    void dispatch(Notification notification);
}
