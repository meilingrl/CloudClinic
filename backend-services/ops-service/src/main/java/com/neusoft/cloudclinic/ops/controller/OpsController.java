package com.neusoft.cloudclinic.ops.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.CurrentUser;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.ops.dto.OpsActorContext;
import com.neusoft.cloudclinic.ops.application.OpsAggregationService;
import com.neusoft.cloudclinic.ops.dto.OpsAggregateResponse;
import com.neusoft.cloudclinic.ops.dto.OpsCommandRequest;
import com.neusoft.cloudclinic.ops.dto.OpsCommandResponse;
import com.neusoft.cloudclinic.ops.dto.OpsEventStream;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ops")
public class OpsController {

    private final OpsAggregationService aggregationService;

    public OpsController(OpsAggregationService aggregationService) {
        this.aggregationService = aggregationService;
    }

    @GetMapping("/targets")
    public Result<List<String>> targets(@CurrentUser CurrentUserInfo currentUser) {
        return Result.success(aggregationService.targetServiceNames());
    }

    @GetMapping("/events/outbox")
    public Result<OpsAggregateResponse> outbox(@CurrentUser CurrentUserInfo currentUser,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId) {
        return Result.success(aggregationService.aggregate(OpsEventStream.OUTBOX, traceId,
                OpsActorContext.fromCurrentUser(currentUser)));
    }

    @GetMapping("/events/inbox")
    public Result<OpsAggregateResponse> inbox(@CurrentUser CurrentUserInfo currentUser,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId) {
        return Result.success(aggregationService.aggregate(OpsEventStream.INBOX, traceId,
                OpsActorContext.fromCurrentUser(currentUser)));
    }

    @GetMapping("/events/dead-letters")
    public Result<OpsAggregateResponse> deadLetters(@CurrentUser CurrentUserInfo currentUser,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId) {
        return Result.success(aggregationService.aggregate(OpsEventStream.DEAD_LETTER, traceId,
                OpsActorContext.fromCurrentUser(currentUser)));
    }

    @PostMapping("/events/{stream}/{eventId}/replay")
    public Result<OpsCommandResponse> replay(@CurrentUser CurrentUserInfo currentUser,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @PathVariable String stream,
            @PathVariable Long eventId,
            @Valid @RequestBody OpsCommandRequest request) {
        return Result.success(aggregationService.replay(parseStream(stream), eventId, request, traceId,
                idempotencyKey, OpsActorContext.fromCurrentUser(currentUser)));
    }

    @PostMapping("/events/{stream}/{eventId}/skip")
    public Result<OpsCommandResponse> skip(@CurrentUser CurrentUserInfo currentUser,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @PathVariable String stream,
            @PathVariable Long eventId,
            @Valid @RequestBody OpsCommandRequest request) {
        return Result.success(aggregationService.skip(parseStream(stream), eventId, request, traceId,
                idempotencyKey, OpsActorContext.fromCurrentUser(currentUser)));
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
