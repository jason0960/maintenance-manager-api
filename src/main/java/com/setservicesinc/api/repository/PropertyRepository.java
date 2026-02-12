package com.setservicesinc.api.repository;

import com.setservicesinc.api.model.Property;
import com.setservicesinc.api.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PropertyRepository extends JpaRepository<Property, Long> {

    List<Property> findByManager(User manager);

    List<Property> findByManagerId(Long managerId);

    List<Property> findByCompanyId(Long companyId);
}
