package br.com.easyescala.workforce.data;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

/**
 * Filters of the employee list. {@code scopeDepartmentIds} null means every department of the company;
 * {@code departmentIds} null means no department filter. At most one field of the text filter is set.
 */
public record EmployeeSearchCriteria(UUID companyId, Set<UUID> scopeDepartmentIds, Set<UUID> departmentIds,
        TextFilter text, boolean dismissed, LocalDate today, boolean descending) {

    public boolean matchesNothing() {
        return isEmpty(scopeDepartmentIds) || isEmpty(departmentIds);
    }

    private static boolean isEmpty(Set<UUID> ids) {
        return ids != null && ids.isEmpty();
    }

    public record TextFilter(String nameLike, String cpfLike) {

        public static final TextFilter NONE = new TextFilter(null, null);
    }
}
