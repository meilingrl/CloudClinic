package com.neusoft.cloudclinic.ops.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.ops.application.OpsAggregationService;
import com.neusoft.cloudclinic.ops.dto.OpsActorContext;
import com.neusoft.cloudclinic.ops.dto.OpsAggregateResponse;
import com.neusoft.cloudclinic.ops.dto.OpsCommandRequest;
import com.neusoft.cloudclinic.ops.dto.OpsCommandResponse;
import com.neusoft.cloudclinic.ops.dto.OpsEventStream;
import com.neusoft.cloudclinic.ops.security.ServiceTokenGuard;
import jakarta.validation.Valid;
import io.jsonwebtoken.Claims;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal/ops")
public class InternalOpsController {

    private final OpsAggregationService aggregationService;
    private final ServiceTokenGuard serviceTokenGuard;

    public InternalOpsController(OpsAggregationService aggregationService, ServiceTokenGuard serviceTokenGuard) {
        this.aggregationService = aggregationService;
        this.serviceTokenGuard = serviceTokenGuard;
    }

    @GetMapping("/events/outbox")
    public Result<OpsAggregateResponse> outbox(@RequestHeader(SecurityConstants.AUTHORIZATION_HEADER) String auth,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @RequestHeader(value = SecurityConstants.X_TENANT, required = false) String tenant) {
        Claims claims = serviceTokenGuard.requireScope(auth, OpsEventStream.OUTBOX.readScope(), traceId);
        return Result.success(aggregationService.aggregate(OpsEventStream.OUTBOX, traceId,
                OpsActorContext.fromClaims(claims, tenant)));
    }

    @GetMapping("/events/inbox")
    public Result<OpsAggregateResponse> inbox(@RequestHeader(SecurityConstants.AUTHORIZATION_HEADER) String auth,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @RequestHeader(value = SecurityConstants.X_TENANT, required = false) String tenant) {
        Claims claims = serviceTokenGuard.requireScope(auth, OpsEventStream.INBOX.readScope(), traceId);
        return Result.success(aggregationService.aggregate(OpsEventStream.INBOX, traceId,
                OpsActorContext.fromClaims(claims, tenant)));
    }

    @GetMapping("/events/dead-letters")
    public Result<OpsAggregateResponse> deadLetters(
            @RequestHeader(SecurityConstants.AUTHORIZATION_HEADER) String auth,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @RequestHeader(value = SecurityConstants.X_TENANT, required = false) String tenant) {
        Claims claims = serviceTokenGuard.requireScope(auth, OpsEventStream.DEAD_LETTER.readScope(), traceId);
        return Result.success(aggregationService.aggregate(OpsEventStream.DEAD_LETTER, traceId,
                OpsActorContext.fromClaims(claims, tenant)));
    }

    @PostMapping("/events/{stream}/{eventId}/replay")
    public Result<OpsCommandResponse> replay(@RequestHeader(SecurityConstants.AUTHORIZATION_HEADER) String auth,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @PathVariable String stream,
            @PathVariable Long eventId,
            @Valid @RequestBody OpsCommandRequest request) {
        Claims claims = serviceTokenGuard.requireScope(auth, "ops.event.replay", traceId);
        return Result.success(aggregationService.replay(parseStream(stream), eventId, request, traceId,
                idempotencyKey, OpsActorContext.fromClaims(claims, request.tenant())));
    }

    @PostMapping("/events/{stream}/{eventId}/skip")
    public Result<OpsCommandResponse> skip(@RequestHeader(SecurityConstants.AUTHORIZATION_HEADER) String auth,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @PathVariable String stream,
            @PathVariable Long eventId,
            @Valid @RequestBody OpsCommandRequest request) {
        Claims claims = serviceTokenGuard.requireScope(auth, "ops.event.skip", traceId);
        return Result.success(aggregationService.skip(parseStream(stream), eventId, request, traceId,
                idempotencyKey, OpsActorContext.fromClaims(claims, request.tenant())));
    }

    private OpsEventStream parseStream(String stream) {
        return switch (stream) {
            case "outbox" -> OpsEventStream.OUTBOX;
            case "inbox" -> OpsEventStream.INBOX;
            case "dead-letters" -> OpsEventStream.DEAD_LETTER;
            default -> throw new IllegalArgumentException("Unsupported stream: " + stream);
        };
    }
}
