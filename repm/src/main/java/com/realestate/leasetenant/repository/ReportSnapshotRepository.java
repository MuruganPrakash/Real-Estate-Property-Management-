package com.realestate.leasetenant.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realestate.leasetenant.model.ReportSnapshot;

public interface ReportSnapshotRepository extends JpaRepository<ReportSnapshot, Integer> {
}