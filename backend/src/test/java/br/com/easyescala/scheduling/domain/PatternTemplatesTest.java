package br.com.easyescala.scheduling.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PatternTemplatesTest {

    @ParameterizedTest(name = "{0} tem {1} dias, {2} de trabalho")
    @CsvSource({"5x2, 7, 5", "12x36, 2, 1", "4x2, 6, 4", "4x3, 7, 4", "24x48, 3, 1", "24x72, 4, 1", "12x60, 3, 1",
        "12x72, 7, 2"})
    void shouldOfferTemplateWithItsCycleLength(String key, int days, int workDays) {
        var template = PatternTemplates.all().stream().filter(item -> item.key().equals(key)).findFirst().orElseThrow();

        assertThat(template.workDays()).hasSize(days);
        assertThat(template.workDays().stream().filter(Boolean::booleanValue)).hasSize(workDays);
    }

    @Test
    void shouldNotOfferSixByOneAndMarkOnlyTwelveByThirtySix() {
        var keys = PatternTemplates.all().stream().map(PatternTemplate::key).toList();
        var flagged = PatternTemplates.all().stream().filter(PatternTemplate::twelveByThirtySix)
                .map(PatternTemplate::key).toList();

        assertThat(keys).doesNotContain("6x1").hasSize(8);
        assertThat(flagged).containsExactly("12x36");
    }

    @Test
    void shouldMarkTwentyFourHourTemplatesAsDependingOnCollectiveAgreement() {
        var flagged = PatternTemplates.all().stream().filter(PatternTemplate::requiresAgreement)
                .map(PatternTemplate::key).toList();

        assertThat(flagged).containsExactly("24x48", "24x72");
    }

    @Test
    void shouldRefusePatternWithoutPositionsOrLongerThanLimit() {
        var tooLong = Collections.nCopies(PatternDefinition.MAX_POSITIONS + 1, PatternPosition.rest());

        assertThatThrownBy(() -> new PatternDefinition("Vazio", false, List.of()))
                .hasFieldOrPropertyWithValue("type", "invalid-pattern-length");
        assertThatThrownBy(() -> new PatternDefinition("Longo", false, tooLong))
                .hasFieldOrPropertyWithValue("field", "positions");
    }
}
