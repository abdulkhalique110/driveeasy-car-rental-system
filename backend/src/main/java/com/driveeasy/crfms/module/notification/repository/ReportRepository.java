package com.driveeasy.crfms.module.notification.repository;

import com.driveeasy.crfms.module.notification.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRepository extends JpaRepository<Report, Long> {
}
