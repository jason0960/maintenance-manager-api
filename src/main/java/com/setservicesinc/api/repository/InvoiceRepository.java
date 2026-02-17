package com.setservicesinc.api.repository;

import com.setservicesinc.api.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    List<Invoice> findByCompanyId(Long companyId);

    List<Invoice> findByWorkOrder_Property_ManagerId(Long managerId);

    Optional<Invoice> findByWorkOrderId(Long workOrderId);

    Optional<Invoice> findTopByOrderByIdDesc();
}
