package com.sb.URLShortener.repository;


import com.sb.URLShortener.model.UrlMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UrlMappingRepository extends JpaRepository<UrlMapping, String> {
    boolean existsByAlias(String alias);
}
