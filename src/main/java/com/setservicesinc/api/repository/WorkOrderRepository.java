package com.setservicesinc.api.repository;

import com.setservicesinc.api.model.WorkOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {

    List<WorkOrder> findBySubmittedById(Long submittedById);

    List<WorkOrder> findByPropertyId(Long propertyId);

    List<WorkOrder> findByProperty_ManagerId(Long managerId);

    List<WorkOrder> findByAssignedToId(Long techId);

    List<WorkOrder> findByProperty_CompanyId(Long companyId);
}
