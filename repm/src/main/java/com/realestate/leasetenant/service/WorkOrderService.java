package com.realestate.leasetenant.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.realestate.leasetenant.dto.WorkOrderDTO;
import com.realestate.leasetenant.exception.ResourceNotFoundException;
import com.realestate.leasetenant.exception.BadRequestException;
import com.realestate.leasetenant.model.WorkOrder;
import com.realestate.leasetenant.model.Technician;
import com.realestate.leasetenant.repository.WorkOrderRepository;
import com.realestate.leasetenant.repository.TechnicianRepository;

import java.time.LocalDateTime;

@Service
public class WorkOrderService {

    @Autowired
    private WorkOrderRepository workOrderRepository;

    @Autowired
    private TechnicianRepository technicianRepository;

    // ✅ Submit Work Order
    public WorkOrder submitRequest(WorkOrderDTO dto) {
        WorkOrder workOrder = new WorkOrder();

        workOrder.setUnitId(dto.getUnitId());
        workOrder.setTenantId(dto.getTenantId());
        workOrder.setDescription(dto.getDescription());

        String priorityInput = dto.getPriority();

        if (priorityInput == null || priorityInput.trim().isEmpty()) {
            throw new BadRequestException("Priority cannot be null or empty");
        }

        try {
            workOrder.setPriority(
                    WorkOrder.Priority.valueOf(priorityInput.trim().toUpperCase())
            );
        } catch (IllegalArgumentException e) {
            throw new BadRequestException(
                    "Invalid priority value: '" + priorityInput +
                    "'. Allowed values: LOW, MEDIUM, HIGH"
            );
        }

        workOrder.setStatus(WorkOrder.Status.OPEN);
        workOrder.setReportedOn(LocalDateTime.now());

        return workOrderRepository.save(workOrder);
    }

    // ✅ Assign Technician
    public WorkOrder assignTechnician(Long id, Integer technicianId) {

        WorkOrder order = workOrderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Work Order with ID " + id + " not found"));

        Technician tech = technicianRepository.findById(technicianId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Technician with ID " + technicianId + " not found"));

        if (tech.getIsAvailable() != null && !tech.getIsAvailable()) {
            throw new BadRequestException("Technician " + tech.getName() + " is currently busy!");
        }

        order.setAssignedTechnicianId(technicianId);
        order.setStatus(WorkOrder.Status.IN_PROGRESS);

        tech.setIsAvailable(false);
        technicianRepository.save(tech);

        return workOrderRepository.save(order);
    }

    // ✅ Update Status
    public WorkOrder updateStatus(Long id, WorkOrder.Status status, String notes) {

        WorkOrder order = workOrderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Work Order with ID " + id + " not found"));

        order.setStatus(status);

        if (notes != null && !notes.isEmpty()) {
            order.setResolutionNotes(notes);
        }

        if (status == WorkOrder.Status.COMPLETED && order.getAssignedTechnicianId() != null) {
            technicianRepository.findById(order.getAssignedTechnicianId())
                    .ifPresent(tech -> {
                        tech.setIsAvailable(true);
                        technicianRepository.save(tech);
                    });
        }

        return workOrderRepository.save(order);
    }

    // ✅ ✅ FIXED: PAGINATED HISTORY
    public Page<WorkOrder> getWorkOrderHistory(int page, int size) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("reportedOn").descending()
        );
        return workOrderRepository.findAll(pageable);
    }
}
