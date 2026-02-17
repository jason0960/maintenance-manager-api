package com.setservicesinc.api.repository;

import com.setservicesinc.api.model.Property;
import com.setservicesinc.api.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PropertyRepository extends JpaRepository<Property, Long> {

    List<Property> findByManager(User manager);

    List<Property> findByManagerId(Long managerId);

    List<Property> findByCompanyId(Long companyId);

    @Query("SELECT DISTINCT p FROM Property p LEFT JOIN FETCH p.units WHERE p.company.id = :companyId")
    List<Property> findByCompanyIdWithUnits(@Param("companyId") Long companyId);

    @Query("SELECT DISTINCT p FROM Property p LEFT JOIN FETCH p.units WHERE p.manager.id = :managerId")
    List<Property> findByManagerIdWithUnits(@Param("managerId") Long managerId);
}
