
package com.realestate.leasetenant.service.impl;

import com.realestate.leasetenant.dto.*;
import com.realestate.leasetenant.model.ReportSnapshot;
import com.realestate.leasetenant.repository.ReportSnapshotRepository;
import com.realestate.leasetenant.service.ReportService;
import com.realestate.leasetenant.util.CsvExportUtil;
import com.realestate.leasetenant.util.PdfExportUtil;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class ReportServiceImpl implements ReportService {

    // Define the logger instance explicitly for ReportServiceImpl tracking
    private static final Logger log = LoggerFactory.getLogger(ReportServiceImpl.class);

    private final ReportSnapshotRepository reportSnapshotRepository;
    private final JdbcTemplate jdbcTemplate;

    private static final Set<String> VALID_TYPES =
            Set.of("OCCUPANCY", "DELINQUENCY", "MAINTENANCE", "TAX");

    private static final Set<String> VALID_FORMATS =
            Set.of("CSV", "PDF");

    public ReportServiceImpl(JdbcTemplate jdbcTemplate, ReportSnapshotRepository reportSnapshotRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.reportSnapshotRepository = reportSnapshotRepository;
    }

    // RAW SQL for reporting = faster & safer
    @Override
    public List<OccupancyReportDTO> getOccupancyReport() {
        log.info("Fetching real-time property occupancy portfolio distributions.");
        String sql = """
            SELECT p.name,
                   COUNT(u.unitId),
                   COALESCE(SUM(CASE WHEN u.availabilityStatus='OCCUPIED' THEN 1 ELSE 0 END),0),
                   COALESCE(SUM(CASE WHEN u.availabilityStatus='AVAILABLE' THEN 1 ELSE 0 END),0)
            FROM Property p
            JOIN Unit u ON p.propertyId = u.propertyId
            GROUP BY p.name
        """;

        List<OccupancyReportDTO> results = jdbcTemplate.query(sql, (rs, rowNum) -> {
            OccupancyReportDTO dto = new OccupancyReportDTO();
            dto.setPropertyName(rs.getString(1));
            dto.setTotalUnits(rs.getInt(2));
            dto.setOccupiedUnits(rs.getInt(3));
            dto.setAvailableUnits(rs.getInt(4));
            return dto;
        });

        log.debug("Successfully mapped {} occupancy records from structural entities.", results.size());
        return results;
    }

    @Override
    public List<DelinquencyAgingDTO> getDelinquencyAging() {
        log.info("Calculating chronological arrears aging datasets for outstanding liabilities.");
        String sql = """
            SELECT CONCAT(t.firstName,' ',t.lastName),
                   i.amountDue,
                   DATEDIFF(CURDATE(), i.dueDate)
            FROM Invoice i
            JOIN Lease l ON i.leaseId = l.leaseId
            JOIN Tenant t ON l.tenantId = t.tenantId
            WHERE i.status IN ('UNPAID','OVERDUE') AND i.dueDate < CURDATE()
        """;

        List<DelinquencyAgingDTO> results = jdbcTemplate.query(sql, (rs, i) -> {
            DelinquencyAgingDTO dto = new DelinquencyAgingDTO();
            dto.setTenantName(rs.getString(1));
            dto.setAmountDue(rs.getBigDecimal(2));
            dto.setDaysOverdue(rs.getInt(3));
            return dto;
        });

        log.debug("Identified {} records meeting past due operational aging criteria markers.", results.size());
        return results;
    }

    @Override
    public MaintenanceKpiDTO getMaintenanceKpis() {
        log.info("Compiling architectural maintenance indicators across active work execution flows.");
        String sql = "SELECT status, COUNT(*) FROM WorkOrder GROUP BY status";
        MaintenanceKpiDTO kpi = new MaintenanceKpiDTO();

        jdbcTemplate.query(sql, rs -> {
            String status = rs.getString(1);
            long count = rs.getLong(2);
            log.trace("Mapping raw WorkOrder aggregation row payload -> Status: {}, Count: {}", status, count);
            switch (status) {
                case "OPEN" -> kpi.setOpenRequests(count);
                case "IN_PROGRESS" -> kpi.setInProgressRequests(count);
                case "COMPLETED" -> kpi.setCompletedRequests(count);
            }
        });

        // Average resolution time
//        String avgSql = """
//            SELECT COALESCE(AVG(TIMESTAMPDIFF(HOUR, reportedOn, NOW())),0)
//            FROM WorkOrder
//            WHERE status = 'COMPLETED'
//        """;
        
//     // Inside ReportServiceImpl.java -> getMaintenanceKpis()
        String avgSql = """
            SELECT COALESCE(AVG(TIMESTAMPDIFF(HOUR, reportedOn, completedOn)), 0)
            FROM WorkOrder
            WHERE status = 'COMPLETED'
        """;

        Double avgHours = jdbcTemplate.queryForObject(avgSql, Double.class);
        log.debug("Calculated current average historical resolution performance delta metric: {} hrs", avgHours);

     // ✅ Added this mapping line so your business calculation logic isn't lost!
        if (avgHours != null) {
            kpi.setAverageResolutionTimeHours(avgHours);
        }
        
        return kpi;
    }

    @Override
    public List<TaxReportDTO> getTaxReport() {
        log.info("Aggregating tax compliance summaries for financial owner distribution profiles.");
        String sql = """
            SELECT ownerId,
                   COALESCE(SUM(grossRent),0),
                   COALESCE(SUM(expenses),0),
                   COALESCE(SUM(netPayout),0)
            FROM OwnerStatement
            GROUP BY ownerId
        """;

        List<TaxReportDTO> results = jdbcTemplate.query(sql, (rs, i) -> {
            TaxReportDTO dto = new TaxReportDTO();
            dto.setOwnerId(rs.getInt(1));
            dto.setGrossRent(rs.getBigDecimal(2));
            dto.setExpenses(rs.getBigDecimal(3));
            dto.setNetPayout(rs.getBigDecimal(4));
            return dto;
        });

        log.debug("Compiled records for {} unique owner ledger account keys.", results.size());
        return results;
    }

    @Override
    public byte[] exportReport(ReportRequestDTO request) {
        log.info("Initializing binary pipeline output construction framework requested via controller.");

        if (request.getReportType() == null || request.getReportType().isBlank()) {
            log.warn("Export rejected: Missing parameter validation signature 'reportType'.");
            throw new IllegalArgumentException("Report type is required");
        }

        String type = request.getReportType().toUpperCase();
        String format = request.getFormat() != null ? request.getFormat().toUpperCase() : "CSV";

        log.info("Validating parameters target criteria context boundary indicators. Target classification: {}, Extension layout target: {}", type, format);

        if (!VALID_TYPES.contains(type)) {
            log.error("Export canceled: Target classification indicator value [{}] violates matching scheme restrictions.", type);
            throw new IllegalArgumentException("Invalid report type");
        }

        if (!VALID_FORMATS.contains(format)) {
            log.error("Export canceled: File layout configuration attribute structure standard profile [{}] not recognized.", format);
            throw new IllegalArgumentException("Invalid format (CSV/PDF only)");
        }

        if (!request.isValidDateRange()) {
            log.warn("Export rejected: Chronological lookup range variables mismatch structural date verification schemas.");
            throw new IllegalArgumentException("Invalid date range");
        }

        // Save snapshot
        saveSnapshot(type, format);

        /* ======== PDF ======== */
        if ("PDF".equals(format)) {
            log.info("Compiling dynamic PDF data streams to deliver localized data snapshots.");
            return switch (type) {
                case "OCCUPANCY" -> handleEmpty(PdfExportUtil.occupancyPdf(getOccupancyReport()));
                case "DELINQUENCY" -> handleEmpty(PdfExportUtil.delinquencyPdf(getDelinquencyAging()));
                case "MAINTENANCE" -> handleEmpty(PdfExportUtil.maintenanceKpiPdf(getMaintenanceKpis()));
                case "TAX" -> handleEmpty(PdfExportUtil.taxPdf(getTaxReport()));
                default -> {
                    log.error("Unhandled fallback pathway hit for unsupported PDF module variant generation type: {}", type);
                    throw new UnsupportedOperationException("PDF not supported");
                }
            };
        }

        log.info("Compiling raw comma-separated spreadsheet text arrays for disk serialization mapping.");
        return switch (type) {
            case "OCCUPANCY" -> handleEmpty(CsvExportUtil.occupancyCsv(getOccupancyReport()));
            case "DELINQUENCY" -> handleEmpty(CsvExportUtil.delinquencyCsv(getDelinquencyAging()));
            case "MAINTENANCE" -> handleEmpty(CsvExportUtil.maintenanceKpiCsv(getMaintenanceKpis()));
            case "TAX" -> handleEmpty(CsvExportUtil.taxCsv(getTaxReport()));
            default -> {
                log.error("Unhandled fallback pathway hit for unsupported CSV module variant generation type: {}", type);
                throw new UnsupportedOperationException("Unknown report");
            }
        };
    }

    private byte[] handleEmpty(byte[] data) {
        if (data == null || data.length == 0) {
            log.warn("The structured export compiler step detected zero database line entries. Emitting placeholder system text array.");
            return "No data available".getBytes();
        }
        return data;
    }

    private void saveSnapshot(String reportType, String format) {
        log.info("Persisting tracking snapshot audit record history tracking metrics downstream into persistent DB storage layer.");
        ReportSnapshot snapshot = new ReportSnapshot();
        snapshot.setReportType(reportType);
        snapshot.setGeneratedOn(java.time.LocalDateTime.now());

        // Example logical payload path (even if file is not physically stored)
        String dynamicUrl = "/exports/" + reportType.toLowerCase() + "." + format.toLowerCase();
        snapshot.setPayloadUrl(dynamicUrl);

        // Dummy user for now (since auth not implemented)
        snapshot.setGeneratedBy(1);

        try {
            reportSnapshotRepository.save(snapshot);
            log.info("Audit trail snap index recorded successfully with payload metadata routing address key lookup index at: {}", dynamicUrl);
        } catch (Exception ex) {
            log.error("Non-fatal exception occurred writing backup historical context trace variables inside system DB tracking nodes.", ex);
        }
    }
}