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
class ComparisonServiceTest {

    @Mock
    private OpportunityRepository repository;

    private ComparisonService service;

    @BeforeEach
    void setUp() {
        service = new ComparisonService(repository);
    }

    @Test
    void comparesTwoOpportunitiesFieldByField() {
        when(repository.findById("OPP-101")).thenReturn(Optional.of(InvestmentServiceTest.coldStorage()));
        when(repository.findById("OPP-102")).thenReturn(Optional.of(InvestmentServiceTest.whisky()));

        ComparisonResult result = service.compare("OPP-101", "OPP-102");

        assertThat(result.left().id()).isEqualTo("OPP-101");
        assertThat(result.right().id()).isEqualTo("OPP-102");
        assertThat(result.differences()).hasSize(5);
        assertThat(result.differences())
                .filteredOn(difference -> difference.field().equals("lockInMonths"))
                .singleElement()
                .satisfies(difference -> {
                    assertThat(difference.leftValue()).isEqualTo("24");
                    assertThat(difference.rightValue()).isEqualTo("60");
                });
        assertThat(result.notes()).anySatisfy(note ->
                assertThat(note).isEqualTo("OPP-101 has a 36-month shorter lock-in than OPP-102."));
        assertThat(result.notes()).anySatisfy(note ->
                assertThat(note).contains("low risk").contains("medium risk"));
    }

    @Test
    void rejectsComparingAnOpportunityWithItself() {
        assertThatThrownBy(() -> service.compare("OPP-101", "OPP-101"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("two different opportunities");
    }

    @Test
    void rejectsUnknownOpportunity() {
        when(repository.findById("OPP-101")).thenReturn(Optional.of(InvestmentServiceTest.coldStorage()));
        when(repository.findById("OPP-999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.compare("OPP-101", "OPP-999"))
                .isInstanceOf(OpportunityNotFoundException.class);
    }
}
