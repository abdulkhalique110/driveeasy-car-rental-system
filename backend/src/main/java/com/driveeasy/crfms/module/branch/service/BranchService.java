package com.driveeasy.crfms.module.branch.service;

import com.driveeasy.crfms.exception.BusinessRuleException;
import com.driveeasy.crfms.module.branch.model.Branch;
import com.driveeasy.crfms.module.branch.repository.BranchRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BranchService {

    private final BranchRepository branchRepository;

    public BranchService(BranchRepository branchRepository) {
        this.branchRepository = branchRepository;
    }

    public List<Branch> getAllBranches() {
        return branchRepository.findAll();
    }

    public Branch getBranchById(Long id) {
        return branchRepository.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Branch not found with id: " + id, HttpStatus.NOT_FOUND));
    }

    public Branch createBranch(Branch branch) {
        return branchRepository.save(branch);
    }

    public Branch updateBranch(Long id, Branch updated) {
        Branch existing = getBranchById(id);
        existing.setBranchName(updated.getBranchName());
        existing.setCity(updated.getCity());
        existing.setAddress(updated.getAddress());
        existing.setPhone(updated.getPhone());
        return branchRepository.save(existing);
    }

    public void deleteBranch(Long id) {
        if (!branchRepository.existsById(id)) {
            throw new BusinessRuleException("Branch not found with id: " + id, HttpStatus.NOT_FOUND);
        }
        branchRepository.deleteById(id);
    }
}
