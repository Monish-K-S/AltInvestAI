package com.altinvest.altinvestai.controller;

import com.altinvest.altinvestai.dto.OpportunityResponse;
import com.altinvest.altinvestai.service.OpportunityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/opportunities")
public class OpportunityController {

    private final OpportunityService service;

    public OpportunityController(OpportunityService service) {
        this.service = service;
    }

    @GetMapping
    public List<OpportunityResponse> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public OpportunityResponse get(@PathVariable String id) {
        return service.findById(id);
    }
}
