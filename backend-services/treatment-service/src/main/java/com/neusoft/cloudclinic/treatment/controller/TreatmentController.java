package com.neusoft.cloudclinic.treatment.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.CurrentUser;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.treatment.application.TreatmentApplicationService;
import com.neusoft.cloudclinic.treatment.domain.TreatmentTaskType;
import com.neusoft.cloudclinic.treatment.dto.CompleteTaskRequest;
import com.neusoft.cloudclinic.treatment.dto.CreateTreatmentExecutionRecordRequest;
import com.neusoft.cloudclinic.treatment.dto.TreatmentExecutionRecordResponse;
import com.neusoft.cloudclinic.treatment.dto.TreatmentTaskResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/treatment")
public class TreatmentController {

    private final TreatmentApplicationService treatmentApplicationService;

    public TreatmentController(TreatmentApplicationService treatmentApplicationService) {
        this.treatmentApplicationService = treatmentApplicationService;
    }

    @GetMapping("/tasks/{taskId}")
    public Result<TreatmentTaskResponse> getTask(@PathVariable Long taskId) {
        return Result.success(treatmentApplicationService.getTask(taskId));
    }

    @GetMapping("/tasks/mine")
    public Result<List<TreatmentTaskResponse>> listMine(@CurrentUser CurrentUserInfo currentUser) {
        return Result.success(treatmentApplicationService.listMine(currentUser));
    }

    @GetMapping("/tasks")
    public Result<List<TreatmentTaskResponse>> listByType(@RequestParam TreatmentTaskType taskType) {
        return Result.success(treatmentApplicationService.listByType(taskType));
    }

    @PostMapping("/tasks/{taskId}/accept")
    public Result<TreatmentTaskResponse> accept(@CurrentUser CurrentUserInfo currentUser,
            @PathVariable Long taskId) {
        return Result.success(treatmentApplicationService.accept(currentUser, taskId));
    }

    @PostMapping("/tasks/{taskId}/start")
    public Result<TreatmentTaskResponse> start(@CurrentUser CurrentUserInfo currentUser,
            @PathVariable Long taskId) {
        return Result.success(treatmentApplicationService.start(currentUser, taskId));
    }

    @PostMapping("/tasks/{taskId}/complete")
    public Result<TreatmentTaskResponse> complete(@CurrentUser CurrentUserInfo currentUser,
            @PathVariable Long taskId, @Valid @RequestBody CompleteTaskRequest request) {
        return Result.success(treatmentApplicationService.complete(currentUser, taskId, request));
    }

    @PostMapping("/tasks/{taskId}/execution-records")
    public Result<TreatmentExecutionRecordResponse> createExecutionRecord(@CurrentUser CurrentUserInfo currentUser,
            @PathVariable Long taskId, @Valid @RequestBody CreateTreatmentExecutionRecordRequest request) {
        return Result.success(treatmentApplicationService.createExecutionRecord(currentUser, taskId, request));
    }

    @GetMapping("/tasks/{taskId}/execution-records")
    public Result<List<TreatmentExecutionRecordResponse>> listExecutionRecords(@PathVariable Long taskId) {
        return Result.success(treatmentApplicationService.listExecutionRecords(taskId));
    }
}
