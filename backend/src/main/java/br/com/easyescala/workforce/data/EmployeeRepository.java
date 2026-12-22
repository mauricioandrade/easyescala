package br.com.easyescala.workforce.data;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    Optional<Employee> findByIdAndCompanyId(UUID id, UUID companyId);

    Optional<Employee> findByCompanyIdAndCpf(UUID companyId, String cpf);

    @Query("select e from Employee e where e.companyId = :companyId and lower(e.email) = lower(:email)")
    List<Employee> findByEmail(@Param("companyId") UUID companyId, @Param("email") String email);
}
