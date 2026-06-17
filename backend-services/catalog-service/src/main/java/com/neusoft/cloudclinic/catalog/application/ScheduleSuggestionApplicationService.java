package com.neusoft.cloudclinic.catalog.application;

import com.neusoft.cloudclinic.catalog.dto.ScheduleSuggestionCreateRequest;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import org.springframework.stereotype.Service;

@Service
public class ScheduleSuggestionApplicationService {

    public Object createScheduleSuggestion(ScheduleSuggestionCreateRequest request, CurrentUserInfo operator) {
        throw new BusinessException(ErrorCode.CAPABILITY_NOT_READY);
    }
}
