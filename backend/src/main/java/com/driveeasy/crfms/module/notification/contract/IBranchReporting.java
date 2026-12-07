package com.driveeasy.crfms.module.notification.contract;

import java.util.Map;

/**
 * Interface Segregation Principle (ISP):
 * Focused interface for FleetManager and Admin analytics & report exports.
 */
public interface IBranchReporting {
    Map<String, Object> getAnalyticsDashboard();
    byte[] exportReportPdf(String reportType, Long branchId);
    byte[] exportReportExcel(String reportType, Long branchId);
}
