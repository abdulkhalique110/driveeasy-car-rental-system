package com.driveeasy.crfms.module.user.repository;

import com.driveeasy.crfms.module.user.model.BranchStaff;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BranchStaffRepository extends JpaRepository<BranchStaff, Long> {
    List<BranchStaff> findByBranchId(Long branchId);
}
