package com.servicehub.repository;

import com.servicehub.model.ServiceOffering;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceOfferingRepository extends JpaRepository<ServiceOffering, Long> {
    Page<ServiceOffering> findByActiveTrue(Pageable pageable);
    Page<ServiceOffering> findByActiveTrueAndCategoryIgnoreCase(String category, Pageable pageable);
}
