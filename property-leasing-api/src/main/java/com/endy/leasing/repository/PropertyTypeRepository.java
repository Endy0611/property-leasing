package com.endy.leasing.repository;

import com.endy.leasing.model.entity.PropertyType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PropertyTypeRepository extends JpaRepository<PropertyType, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    @Query("""
            select t from PropertyType t
            where :q is null or lower(t.name) like lower(concat('%', cast(:q as string), '%'))
               or lower(coalesce(t.description, '')) like lower(concat('%', cast(:q as string), '%'))
            """)
    Page<PropertyType> search(@Param("q") String q, Pageable pageable);
}
