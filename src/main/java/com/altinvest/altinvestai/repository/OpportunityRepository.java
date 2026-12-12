package com.altinvest.altinvestai.repository;

import com.altinvest.altinvestai.entity.Opportunity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpportunityRepository extends JpaRepository<Opportunity, String> { }
