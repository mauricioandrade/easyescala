package br.com.easyescala.workforce.service;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.workforce.data.EmployeeSearchCriteria.TextFilter;
import org.junit.jupiter.api.Test;

class SearchTextTest {

    @Test
    void shouldSearchCpfDigitsWhenTextLooksLikeCpf() {
        var filter = SearchText.parse(" 529.982-2 ");

        assertThat(filter).isEqualTo(new TextFilter(null, "%5299822%"));
    }

    @Test
    void shouldSearchLowercaseNameWhenTextHasLetters() {
        var filter = SearchText.parse("ANA Souza");

        assertThat(filter).isEqualTo(new TextFilter("%ana souza%", null));
    }

    @Test
    void shouldEscapeLikeWildcardsInName() {
        var filter = SearchText.parse("a_b%c\\");

        assertThat(filter.nameLike()).isEqualTo("%a\\_b\\%c\\\\%");
    }

    @Test
    void shouldNotFilterWhenTextIsBlank() {
        var filter = SearchText.parse("  ");

        assertThat(filter).isEqualTo(TextFilter.NONE);
    }
}
