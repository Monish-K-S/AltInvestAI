package com.altinvest.altinvestai.tools;

import com.altinvest.altinvestai.agent.ToolCallRecorder;
import com.altinvest.altinvestai.dto.OpportunityResponse;
import com.altinvest.altinvestai.service.ComparisonResult;
import com.altinvest.altinvestai.service.ComparisonService;
import com.altinvest.altinvestai.service.ExitConditions;
import com.altinvest.altinvestai.service.InvestmentCalculation;
import com.altinvest.altinvestai.service.InvestmentService;
import com.altinvest.altinvestai.service.OpportunityService;
import com.altinvest.altinvestai.service.RiskFacts;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class OpportunityTools {

    private final OpportunityService opportunityService;
    private final InvestmentService investmentService;
    private final ComparisonService comparisonService;
    private final ToolCallRecorder recorder;

    public OpportunityTools(OpportunityService opportunityService,
                            InvestmentService investmentService,
                            ComparisonService comparisonService,
                            ToolCallRecorder recorder) {
        this.opportunityService = opportunityService;
        this.investmentService = investmentService;
        this.comparisonService = comparisonService;
        this.recorder = recorder;
    }

    @Tool(name = "getAllOpportunities",
            description = "List every available investment opportunity with unit price, units left, "
                    + "expected return range, risk rating, lock-in and exit terms. Use this when the "
                    + "investor asks what is available or what they can choose from.")
    public List<OpportunityResponse> getAllOpportunities() {
        recorder.record("getAllOpportunities");
        return opportunityService.findAll();
    }

    @Tool(name = "getOpportunity",
            description = "Fetch the full details of one opportunity by its id. Use this when the investor "
                    + "asks about a specific opportunity.")
    public OpportunityResponse getOpportunity(
            @ToolParam(description = "Opportunity id exactly as listed, for example OPP-101")
            String opportunityId) {
        recorder.record("getOpportunity");
        return opportunityService.findById(opportunityId);
    }

    @Tool(name = "compareOpportunities",
            description = "Compare two opportunities field by field: unit price, expected return range, risk, "
                    + "lock-in months and units left, plus factual differences. Use this whenever the investor "
                    + "asks how two opportunities differ.")
    public ComparisonResult compareOpportunities(
            @ToolParam(description = "Id of the first opportunity, for example OPP-101") String leftId,
            @ToolParam(description = "Id of the second opportunity, for example OPP-102") String rightId) {
        recorder.record("compareOpportunities");
        return comparisonService.compare(leftId, rightId);
    }

    @Tool(name = "calculateInvestment",
            description = "Calculate how many whole units a given amount of Indian rupees can buy, the total "
                    + "cost, any money left over, and whether enough units remain. Use this for every question "
                    + "about affordability or what a budget buys. Never do this arithmetic yourself.")
    public InvestmentCalculation calculateInvestment(
            @ToolParam(description = "Opportunity id exactly as listed, for example OPP-102") String opportunityId,
            @ToolParam(description = "Amount the investor wants to invest, in Indian rupees, for example 50000")
            BigDecimal amount) {
        recorder.record("calculateInvestment");
        return investmentService.calculate(opportunityId, amount);
    }

    @Tool(name = "getExitConditions",
            description = "Get the lock-in period and exit rules for an opportunity, including whether early "
                    + "exit is possible. Use this for any question about getting money back, selling, liquidity "
                    + "or lock-in.")
    public ExitConditions getExitConditions(
            @ToolParam(description = "Opportunity id exactly as listed, for example OPP-102")
            String opportunityId) {
        recorder.record("getExitConditions");
        return investmentService.exitConditions(opportunityId);
    }

    @Tool(name = "explainRisk",
            description = "Get the risk rating, expected return range and mandatory risk caveats for an "
                    + "opportunity, including whether capital can be lost. Use this for any question about "
                    + "safety, risk or whether returns are guaranteed.")
    public RiskFacts explainRisk(
            @ToolParam(description = "Opportunity id exactly as listed, for example OPP-103")
            String opportunityId) {
        recorder.record("explainRisk");
        return investmentService.riskFacts(opportunityId);
    }
}
