package org.lab2.gateway.controller;

import org.lab2.dto.FlightResponse;
import org.lab2.dto.PaginationResponse;
import org.lab2.dto.PrivilegeInfoResponse;
import org.lab2.dto.TicketPurchaseRequest;
import org.lab2.dto.TicketPurchaseResponse;
import org.lab2.dto.TicketResponse;
import org.lab2.dto.UserInfoResponse;
import org.lab2.gateway.service.GatewayService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class GatewayController {

    private final GatewayService gatewayService;

    public GatewayController(GatewayService gatewayService) {
        this.gatewayService = gatewayService;
    }

    @GetMapping("/flights")
    public PaginationResponse<FlightResponse> getFlights(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return gatewayService.getFlights(page, size);
    }

    @GetMapping("/privilege")
    public PrivilegeInfoResponse getPrivilege(@AuthenticationPrincipal Jwt jwt) {
        return gatewayService.getPrivilege(jwt.getSubject());
    }

    @GetMapping("/tickets")
    public List<TicketResponse> getTickets(@AuthenticationPrincipal Jwt jwt) {
        return gatewayService.getTickets(jwt.getSubject());
    }

    @GetMapping("/tickets/{ticketUid}")
    public TicketResponse getTicket(@PathVariable UUID ticketUid,
                                    @AuthenticationPrincipal Jwt jwt) {
        return gatewayService.getTicket(ticketUid, jwt.getSubject());
    }

    @GetMapping("/me")
    public UserInfoResponse getMe(@AuthenticationPrincipal Jwt jwt) {
        return gatewayService.getMe(jwt.getSubject());
    }

    @PostMapping("/tickets")
    public TicketPurchaseResponse purchase(@AuthenticationPrincipal Jwt jwt,
                                           @RequestBody TicketPurchaseRequest request) {
        return gatewayService.purchase(jwt.getSubject(), request);
    }

    @DeleteMapping("/tickets/{ticketUid}")
    public ResponseEntity<Void> refund(@PathVariable UUID ticketUid,
                                       @AuthenticationPrincipal Jwt jwt) {
        gatewayService.refund(ticketUid, jwt.getSubject(), jwt.getTokenValue());
        return ResponseEntity.noContent().build();
    }
}
