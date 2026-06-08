package com.realestate.leasetenant.service;
import com.realestate.leasetenant.dto.*;

import java.util.List;

public interface ReportService {

    List<OccupancyReportDTO> getOccupancyReport();

    List<DelinquencyAgingDTO> getDelinquencyAging();

    MaintenanceKpiDTO getMaintenanceKpis();
    
    List<TaxReportDTO> getTaxReport();

    byte[] exportReport(ReportRequestDTO request);
}
