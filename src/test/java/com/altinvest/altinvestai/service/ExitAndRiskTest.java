package com.altinvest.altinvestai.service;

import com.altinvest.altinvestai.exception.OpportunityNotFoundException;
import com.altinvest.altinvestai.repository.OpportunityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExitAndRiskTest {

    @Mock
    private OpportunityRepository repository;

    private InvestmentService service;

    @BeforeEach
    void setUp() {
        service = new InvestmentService(repository);
    }

    @Test
    void reportsLockInAndNoEarlyExit() {
        when(repository.findById("OPP-102")).thenReturn(Optional.of(InvestmentServiceTest.whisky()));

        ExitConditions result = service.exitConditions("OPP-102");

        assertThat(result.lockInMonths()).isEqualTo(60);
        assertThat(result.exit()).isEqualTo("No early exit.");
        assertThat(result.notes()).anySatisfy(note ->
                assertThat(note).contains("locked for 60 months"));
        assertThat(result.notes()).contains("No early exit is available.");
        assertThat(result.notes()).contains(
                "Only the stated exit terms are known; no further process details are available.");
    }

    @Test
    void reportsBuyerAvailabilityCondition() {
        when(repository.findById("OPP-101")).thenReturn(Optional.of(InvestmentServiceTest.coldStorage()));

        ExitConditions result = service.exitConditions("OPP-101");

        assertThat(result.lockInMonths()).isEqualTo(24);
        assertThat(result.notes()).anySatisfy(note ->
                assertThat(note).contains("buyer availability"));
    }

    @Test
    void explainsHighRiskAndPossibleCapitalLoss() {
        when(repository.findById("OPP-103")).thenReturn(Optional.of(InvestmentServiceTest.film()));

        RiskFacts result = service.riskFacts("OPP-103");

        assertThat(result.risk()).isEqualTo("HIGH");
        assertThat(result.returnRange()).isEqualTo("0-30%");
        assertThat(result.caveats()).anySatisfy(caveat ->
                assertThat(caveat).contains("capital can be lost"));
        assertThat(result.caveats()).anySatisfy(caveat ->
                assertThat(caveat).contains("A 0% outcome"));
        assertThat(result.caveats()).contains("No capital-protection information is available.");
    }

    @Test
    void neverDescribesLowRiskAsGuaranteed() {
        when(repository.findById("OPP-101")).thenReturn(Optional.of(InvestmentServiceTest.coldStorage()));

        RiskFacts result = service.riskFacts("OPP-101");

        assertThat(result.risk()).isEqualTo("LOW");
        assertThat(result.caveats()).anySatisfy(caveat ->
                assertThat(caveat).contains("not a guarantee of returns"));
    }

    @Test
    void rejectsUnknownOpportunityForExitAndRisk() {
        when(repository.findById("OPP-999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.exitConditions("OPP-999"))
                .isInstanceOf(OpportunityNotFoundException.class);
        assertThatThrownBy(() -> service.riskFacts("OPP-999"))
                .isInstanceOf(OpportunityNotFoundException.class);
    }
}
