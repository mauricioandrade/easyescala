package br.com.easyescala.company;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Platform search over companies.
 *
 * @param text free text matched against legal name, trade name or CNPJ; blank matches every company
 * @param restrictTo when present, only these company ids are searched
 */
public record CompanySearch(String text, Optional<Collection<UUID>> restrictTo) {

    public CompanySearch {
        restrictTo = restrictTo.map(Set::copyOf);
    }

    public static CompanySearch anywhere(String text) {
        return new CompanySearch(text, Optional.empty());
    }

    public static CompanySearch within(Collection<UUID> ids, String text) {
        return new CompanySearch(text, Optional.of(ids));
    }
}
