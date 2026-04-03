package com.example.jobportal.repository;

import com.example.jobportal.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    @Query("SELECT c FROM Company c WHERE " +
            "(:name IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "(:industry IS NULL OR c.industry = :industry)")
    List<Company> findByFilters(
            @Param("name") String name,
            @Param("industry") String industry
    );

    List<Company> findByFeaturedTrue();
}