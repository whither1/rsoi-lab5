package org.lab2.bonus.controller;

import org.lab2.bonus.service.BonusService;
import org.lab2.dto.PrivilegeInfoResponse;
import org.lab2.dto.PrivilegeOperationRequest;
import org.lab2.dto.PrivilegeShortInfo;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/privilege")
public class BonusController {

    private final BonusService bonusService;

    public BonusController(BonusService bonusService) {
        this.bonusService = bonusService;
    }

    @GetMapping
    public PrivilegeInfoResponse getPrivilege(@AuthenticationPrincipal Jwt jwt) {
        return bonusService.getPrivilege(jwt.getSubject());
    }

    @PostMapping
    public PrivilegeShortInfo applyOperation(@AuthenticationPrincipal Jwt jwt,
                                             @RequestBody PrivilegeOperationRequest request) {
        return bonusService.apply(jwt.getSubject(), request);
    }
}
