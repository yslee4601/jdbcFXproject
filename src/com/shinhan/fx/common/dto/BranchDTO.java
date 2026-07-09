package com.shinhan.fx.common.dto;

/** BRANCH 테이블 매핑 VO. */
public class BranchDTO {

    private String branchCode;
    private String branchName;

    public String getBranchCode() {
        return branchCode;
    }

    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }
}
