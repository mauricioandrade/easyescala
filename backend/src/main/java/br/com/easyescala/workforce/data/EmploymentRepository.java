package br.com.easyescala.workforce.data;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmploymentRepository extends JpaRepository<Employment, UUID> {

    List<Employment> findByEmployeeIdInOrderByAdmissionDate(Collection<UUID> employeeIds);

    Optional<Employment> findFirstByEmployeeIdOrderByAdmissionDateDesc(UUID employeeId);
}
