package br.com.easyescala.workforce.data;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    Optional<Employee> findByIdAndCompanyId(UUID id, UUID companyId);

    Optional<Employee> findByCompanyIdAndUserId(UUID companyId, UUID userId);

    Optional<Employee> findByCompanyIdAndCpf(UUID companyId, String cpf);

    @Query("select e from Employee e where e.companyId = :companyId and lower(e.email) = lower(:email)")
    List<Employee> findByEmail(@Param("companyId") UUID companyId, @Param("email") String email);

    @Query("""
            select distinct e.jobTitle from Employee e
            where e.companyId = :companyId and lower(e.jobTitle) like :text escape '\\'
            order by e.jobTitle
            """)
    List<String> findJobTitles(@Param("companyId") UUID companyId, @Param("text") String text, Pageable pageable);
}
