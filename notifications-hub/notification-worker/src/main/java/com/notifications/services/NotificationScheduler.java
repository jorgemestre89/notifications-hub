package com.notifications.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Ejecuta periódicamente el procesamiento y la recuperación
 * de notificaciones.
 */
@Component
//hace que el scheduler se registre cuando la propiedad vale true y también cuando no está definida.
@ConditionalOnProperty(
        name = "notifications.processing.scheduler-enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class NotificationScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationScheduler.class);

    /*definimos el tamaño del BATCH_SIZE = 4 para que coincida con
    * los 4 workers que configuramos en el ThreadPoolTaskExecutor
    * por lo cual va a procesar 4 notificaciones en paralelo por
    * cada lote de notificaiones que levante el scheduler*/
    //private static final int BATCH_SIZE = 4;

    private final NotificationProcessingService notificationProcessingService;
    private final NotificationRecoveryService notificationRecoveryService;
    private final Integer batchSize;

    public NotificationScheduler(NotificationProcessingService notificationProcessingService,
                                 NotificationRecoveryService notificationRecoveryService,
                                 @Value("${notifications.processing.batch-size}") Integer batchSize) {
        this.notificationProcessingService = notificationProcessingService;
        this.notificationRecoveryService = notificationRecoveryService;
        this.batchSize = batchSize;
    }

    /**
     * Procesa periódicamente las notificaciones pendientes.
     */
    @Scheduled(fixedDelayString = "${notifications.processing.interval:PT2S}")
    public void processPendingNotifications() {
        log.debug("Ejecución programada de procesamiento de notificaciones");
        notificationProcessingService.processPendingNotifications(batchSize);
    }

    /**
     * Recupera periódicamente las notificaciones cuyo procesamiento
     * quedó abandonado.
     */
    @Scheduled(fixedDelayString = "${notifications.processing.recovery-interval:PT1M}")
    public void recoverAbandonedNotifications() {
        log.debug("Ejecución programada de recuperación de notificaciones abandonadas");

        int recovered = notificationRecoveryService.recoverAbandonedNotifications(batchSize);

        if (recovered > 0) {
            log.warn(
                    "La tarea programada recupero notificaciones abandonadas cantidadRecuperada={}",
                    recovered
            );
        }
    }
}
