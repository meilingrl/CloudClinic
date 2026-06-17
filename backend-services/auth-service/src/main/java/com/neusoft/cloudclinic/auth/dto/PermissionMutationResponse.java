package com.neusoft.cloudclinic.auth.dto;

import java.util.List;

public class PermissionMutationResponse {

    private int affectedAccountCount;
    private List<Long> affectedAccountIds;

    public int getAffectedAccountCount() {
        return affectedAccountCount;
    }

    public void setAffectedAccountCount(int affectedAccountCount) {
        this.affectedAccountCount = affectedAccountCount;
    }

    public List<Long> getAffectedAccountIds() {
        return affectedAccountIds;
    }

    public void setAffectedAccountIds(List<Long> affectedAccountIds) {
        this.affectedAccountIds = affectedAccountIds;
    }
}
