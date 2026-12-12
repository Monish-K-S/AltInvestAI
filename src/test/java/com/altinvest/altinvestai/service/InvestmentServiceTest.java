package com.altinvest.altinvestai.service;

import com.altinvest.altinvestai.entity.Opportunity;
import com.altinvest.altinvestai.entity.Risk;
import com.altinvest.altinvestai.exception.OpportunityNotFoundException;
import com.altinvest.altinvestai.repository.OpportunityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InvestmentServiceTest {

    @Mock
    private OpportunityRepository repository;

    private InvestmentService service;

    @BeforeEach
    void setUp() {
        service = new InvestmentService(repository);
    }

    @Test
    void buysWholeUnitsWhenAmountIsAnExactMultiple() {
        stub("OPP-101", coldStorage());

        InvestmentCalculation result = service.calculate("OPP-101", new BigDecimal("50000"));

        assertThat(result.unitsAffordable()).isEqualTo(2);
        assertThat(result.totalCost()).isEqualByComparingTo("50000");
        assertThat(result.remaining()).isEqualByComparingTo("0");
        assertThat(result.withinInventory()).isTrue();
        assertThat(result.warnings()).isEmpty();
    }

    @Test
    void reportsAmountLeftOverWhenItIsNotAnExactMultiple() {
        stub("OPP-101", coldStorage());

        InvestmentCalculation result = service.calculate("OPP-101", new BigDecimal("60000"));

        assertThat(result.unitsAffordable()).isEqualTo(2);
        assertThat(result.totalCost()).isEqualByComparingTo("50000");
        assertThat(result.remaining()).isEqualByComparingTo("10000");
        assertThat(result.warnings()).hasSize(1);
        assertThat(result.warnings().get(0)).contains("remain uninvested");
    }

    @Test
    void refusesToSellFractionalUnitsBelowTheUnitPrice() {
        stub("OPP-102", whisky());

        InvestmentCalculation result = service.calculate("OPP-102", new BigDecimal("10000"));

        assertThat(result.unitsAffordable()).isZero();
        assertThat(result.totalCost()).isEqualByComparingTo("0");
        assertThat(result.remaining()).isEqualByComparingTo("10000");
        assertThat(result.warnings()).anySatisfy(warning ->
                assertThat(warning).contains("Minimum investment"));
    }

    @Test
    void capsTheInvestmentAtTheRemainingInventory() {
        stub("OPP-102", whisky());

        InvestmentCalculation result = service.calculate("OPP-102", new BigDecimal("200000"));

        assertThat(result.unitsAffordable()).isEqualTo(3);
        assertThat(result.totalCost()).isEqualByComparingTo("150000");
        assertThat(result.availableUnits()).isEqualTo(3);
        assertThat(result.withinInventory()).isFalse();
        assertThat(result.warnings()).anySatisfy(warning ->
                assertThat(warning).contains("Only 3 units remain"));
    }

    @Test
    void rejectsZeroAmount() {
        assertThatThrownBy(() -> service.calculate("OPP-101", BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("greater than zero");
    }

    @Test
    void rejectsNegativeAmount() {
        assertThatThrownBy(() -> service.calculate("OPP-101", new BigDecimal("-500")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("greater than zero");
    }

    @Test
    void rejectsUnknownOpportunity() {
        when(repository.findById("OPP-999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.calculate("OPP-999", new BigDecimal("50000")))
                .isInstanceOf(OpportunityNotFoundException.class)
                .hasMessageContaining("OPP-999");
    }

    private void stub(String id, Opportunity opportunity) {
        when(repository.findById(id)).thenReturn(Optional.of(opportunity));
    }

    static Opportunity coldStorage() {
        return new Opportunity("OPP-101", "Bengaluru Cold Storage Fund",
                new BigDecimal("25000"), 40, 9, 11, Risk.LOW, 24,
                "Units can be sold back only after the lock-in, subject to buyer availability.");
    }

    static Opportunity whisky() {
        return new Opportunity("OPP-102", "Vintage Whisky Cask Pool",
                new BigDecimal("50000"), 3, 12, 16, Risk.MEDIUM, 60,
                "No early exit.");
    }

    static Opportunity film() {
        return new Opportunity("OPP-103", "Indie Film Slate 2027",
                new BigDecimal("10000"), 500, 0, 30, Risk.HIGH, 36,
                "Returns depend on box office. Capital can be lost.");
    }
}
