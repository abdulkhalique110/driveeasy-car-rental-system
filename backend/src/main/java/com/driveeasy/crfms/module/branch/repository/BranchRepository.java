package com.driveeasy.crfms.module.branch.repository;

import com.driveeasy.crfms.module.branch.model.Branch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BranchRepository extends JpaRepository<Branch, Long> {
    List<Branch> findByCityIgnoreCase(String city);
}
