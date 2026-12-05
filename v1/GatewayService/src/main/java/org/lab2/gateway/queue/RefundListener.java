package org.lab2.gateway.queue;

import org.lab2.gateway.service.GatewayService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Слушатель очереди откатов. Если бонусный сервис снова недоступен, исключение пробрасывается
 * наружу, и сообщение повторно обрабатывается через {@link RabbitConfig} (retry каждые 10 секунд).
 */
@Component
public class RefundListener {

    private final GatewayService gatewayService;
    private final JwtDecoder jwtDecoder;

    public RefundListener(GatewayService gatewayService, JwtDecoder jwtDecoder) {
        this.gatewayService = gatewayService;
        this.jwtDecoder = jwtDecoder;
    }

    @RabbitListener(queues = RabbitConfig.REFUND_QUEUE)
    public void onRefund(RefundMessage message) {
        Jwt jwt = jwtDecoder.decode(message.accessToken());
        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt);

        try {
            SecurityContextHolder.getContext().setAuthentication(authentication);
            gatewayService.processRefund(message.username(), UUID.fromString(message.ticketUid()));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
