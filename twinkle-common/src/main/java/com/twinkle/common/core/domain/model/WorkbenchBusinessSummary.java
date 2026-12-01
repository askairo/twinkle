package com.twinkle.common.core.domain.model;

/** Minimal business-owned, already-authorized workbench projection; never a grant to act. */
public record WorkbenchBusinessSummary(
    Long id, String number, String title, String applicantName, String status) {}
