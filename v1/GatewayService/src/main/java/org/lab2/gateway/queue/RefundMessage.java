package org.lab2.gateway.queue;

/**
 * Сообщение очереди на откат бонусной операции при возврате билета.
 * Access token сохраняется, чтобы слушатель мог выполнить запрос к Bonus Service
 * от имени того же пользователя.
 */
public record RefundMessage(
        String username,
        String ticketUid,
        String accessToken
) {
}
