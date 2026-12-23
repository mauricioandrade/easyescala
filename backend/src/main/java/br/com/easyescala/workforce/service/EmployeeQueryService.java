package br.com.easyescala.workforce.service;

import br.com.easyescala.company.DepartmentDirectory;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.workforce.data.EmployeeRepository;
import br.com.easyescala.workforce.data.EmployeeSearchCriteria;
import br.com.easyescala.workforce.data.EmployeeSearchRepository;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EmployeeQueryService {

    private static final String SORTABLE_PROPERTY = "name";
    private static final int MAX_JOB_TITLES = 20;

    private final EmployeeSearchRepository search;
    private final EmployeeRepository employees;
    private final EmployeeTimelines timelines;
    private final DepartmentDirectory departments;
    private final EmployeeSummaries summaries;

    EmployeeQueryService(EmployeeSearchRepository search, EmployeeRepository employees, EmployeeTimelines timelines,
            DepartmentDirectory departments, EmployeeSummaries summaries) {
        this.search = search;
        this.employees = employees;
        this.timelines = timelines;
        this.departments = departments;
        this.summaries = summaries;
    }

    public Page<EmployeeSummary> list(AccessScope scope, EmployeeListFilter filter, Pageable pageable) {
        var ids = search.search(criteria(scope, filter, isDescending(pageable.getSort())), pageable);
        var content = summaries.of(scope.requireCompanyId(), ids.getContent());
        return new PageImpl<>(content, pageable, ids.getTotalElements());
    }

    public List<String> jobTitles(AccessScope scope, String text) {
        var pattern = SearchText.contains(SearchText.escape(text == null ? "" : text.strip().toLowerCase(Locale.ROOT)));
        return employees.findJobTitles(scope.requireCompanyId(), pattern, PageRequest.of(0, MAX_JOB_TITLES));
    }

    private EmployeeSearchCriteria criteria(AccessScope scope, EmployeeListFilter filter, boolean descending) {
        var companyId = scope.requireCompanyId();
        var scopeIds = scope.allDepartments() ? null : scope.departmentIds();
        return new EmployeeSearchCriteria(companyId, scopeIds, departmentFilter(companyId, filter),
                SearchText.parse(filter.text()), filter.status() == EmployeeListFilter.Status.DISMISSED,
                timelines.today(), descending);
    }

    private Set<UUID> departmentFilter(UUID companyId, EmployeeListFilter filter) {
        if (filter.departmentId() != null && filter.establishmentId() != null) {
            var ofEstablishment = departments.departmentIdsOf(companyId, filter.establishmentId());
            return ofEstablishment.contains(filter.departmentId()) ? Set.of(filter.departmentId()) : Set.of();
        }
        if (filter.departmentId() != null) {
            return Set.of(filter.departmentId());
        }
        return filter.establishmentId() == null ? null : departments.departmentIdsOf(companyId,
                filter.establishmentId());
    }

    private static boolean isDescending(Sort sort) {
        sort.stream().filter(order -> !SORTABLE_PROPERTY.equals(order.getProperty())).findAny().ifPresent(order -> {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "invalid-sort",
                    "Não é possível ordenar por esse campo.");
        });
        var order = sort.getOrderFor(SORTABLE_PROPERTY);
        return order != null && order.isDescending();
    }
}
