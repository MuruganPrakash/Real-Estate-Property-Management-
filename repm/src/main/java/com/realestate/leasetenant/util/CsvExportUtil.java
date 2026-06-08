
package com.realestate.leasetenant.util;

import com.realestate.leasetenant.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CsvExportUtil {

    private static final Logger log = LoggerFactory.getLogger(CsvExportUtil.class);
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static String generateMetadataHeader(String reportTitle) {
        return """
                # =========================================================================
                # REPORT TITLE      : %s
                # GENERATED SYSTEM  : LEASETENANT REAL ESTATE PLATFORM ENGINE
                # EXTRACTION TIME   : %s
                # SECURITY LOG LEVEL: CONFIDENTIAL ACCOUNTANT PORTAL LEDGER
                # =========================================================================
                """.formatted(reportTitle.toUpperCase(), LocalDateTime.now().format(TIMESTAMP_FORMAT));
    }

    public static byte[] occupancyCsv(List<OccupancyReportDTO> data) {
        log.info("Compiling enterprise structured CSV formatting for Occupancy datasets.");
        StringBuilder sb = new StringBuilder(generateMetadataHeader("Occupancy Rate Balance Log"));
        
        sb.append("Property Asset Name,Total Units,Occupied Status,Available Units,Performance Rate %\n");
        data.forEach(d -> sb.append(
                "\"%s\",%d,%d,%d,%.2f\n".formatted(
                        d.getPropertyName().replace("\"", "\"\""),
                        d.getTotalUnits(),
                        d.getOccupiedUnits(),
                        d.getAvailableUnits(),
                        d.getOccupancyRate() // Fixed: Using the correct method from OccupancyReportDTO
                )
        ));
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public static byte[] delinquencyCsv(List<DelinquencyAgingDTO> data) {
        log.info("Compiling enterprise structured CSV formatting for Past Due Arrears.");
        StringBuilder sb = new StringBuilder(generateMetadataHeader("Past Due Arrears Aging Directory"));
        
        sb.append("Responsible Tenant Name,Outstanding Amount Due,Chronological Overdue Window\n");
        data.forEach(d -> sb.append(
                "\"%s\",%.2f,%d Days Overdue\n".formatted(
                        d.getTenantName().replace("\"", "\"\""),
                        d.getAmountDue(),
                        d.getSafeDaysOverdue()
                )
        ));
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }
    
    public static byte[] taxCsv(List<TaxReportDTO> data) {
        log.info("Compiling enterprise structured CSV formatting for Tax Summaries.");
        StringBuilder sb = new StringBuilder(generateMetadataHeader("Owner Tax Statement Performance Summaries"));
        
        sb.append("Owner Account Reference Key ID,Aggregated Gross Rent Collection,Operating Outlays Expenses,Net Payout Transferred Settlement\n");
        data.forEach(d -> sb.append(
                "#OWNER-ACC-%d,%.2f,%.2f,%.2f\n".formatted(
                        d.getOwnerId(),
                        d.getGrossRent(),
                        d.getExpenses(),
                        d.getNetPayout()
                )
        ));
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }
    
    public static byte[] maintenanceKpiCsv(MaintenanceKpiDTO kpi) {
        log.info("Compiling enterprise structured CSV formatting for Structural KPIs.");
        StringBuilder sb = new StringBuilder(generateMetadataHeader("Maintenance Structural KPI Analytics"));
        
        sb.append("Open Repair Orders,Active Work Requests,Completed Fixes\n");
        sb.append(
                "%d,%d,%d\n".formatted(
                        kpi.getOpenRequests(),
                        kpi.getInProgressRequests(),
                        kpi.getCompletedRequests()
                )
        );
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }
}