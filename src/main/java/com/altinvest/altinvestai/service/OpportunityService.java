package com.altinvest.altinvestai.service;

import com.altinvest.altinvestai.dto.OpportunityResponse;
import com.altinvest.altinvestai.exception.OpportunityNotFoundException;
import com.altinvest.altinvestai.repository.OpportunityRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OpportunityService {

    private final OpportunityRepository repository;

    public OpportunityService(OpportunityRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<OpportunityResponse> findAll() {
        return repository.findAll(Sort.by("id")).stream()
                .map(OpportunityResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OpportunityResponse findById(String id) {
        return repository.findById(id)
                .map(OpportunityResponse::from)
                .orElseThrow(() -> new OpportunityNotFoundException(id));
    }
}
