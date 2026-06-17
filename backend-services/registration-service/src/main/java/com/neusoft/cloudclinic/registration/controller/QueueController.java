package com.neusoft.cloudclinic.registration.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.registration.application.RegistrationApplicationService;
import com.neusoft.cloudclinic.registration.dto.QueueTicketResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/registrations/queue")
public class QueueController {

    private final RegistrationApplicationService registrationApplicationService;

    public QueueController(RegistrationApplicationService registrationApplicationService) {
        this.registrationApplicationService = registrationApplicationService;
    }

    @GetMapping
    public Result<List<QueueTicketResponse>> list(@RequestParam Long doctorProfileId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate appointmentDate) {
        return Result.success(registrationApplicationService.listQueue(doctorProfileId, appointmentDate));
    }

    @PostMapping("/call-next")
    public Result<QueueTicketResponse> callNext(@RequestParam Long doctorProfileId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate appointmentDate) {
        return Result.success(registrationApplicationService.callNext(doctorProfileId, appointmentDate));
    }

    @PostMapping("/{ticketId}/call")
    public Result<QueueTicketResponse> call(@PathVariable Long ticketId) {
        return Result.success(registrationApplicationService.call(ticketId));
    }

    @PostMapping("/{ticketId}/skip")
    public Result<QueueTicketResponse> skip(@PathVariable Long ticketId) {
        return Result.success(registrationApplicationService.skip(ticketId));
    }

    @PostMapping("/{ticketId}/recall")
    public Result<QueueTicketResponse> recall(@PathVariable Long ticketId) {
        return Result.success(registrationApplicationService.recall(ticketId));
    }

    @PostMapping("/{ticketId}/accept")
    public Result<QueueTicketResponse> accept(@PathVariable Long ticketId) {
        return Result.success(registrationApplicationService.accept(ticketId));
    }

    @PostMapping("/{ticketId}/complete")
    public Result<QueueTicketResponse> complete(@PathVariable Long ticketId) {
        return Result.success(registrationApplicationService.complete(ticketId));
    }
}
