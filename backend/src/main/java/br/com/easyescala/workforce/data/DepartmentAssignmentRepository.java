package br.com.easyescala.workforce.data;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentAssignmentRepository extends JpaRepository<DepartmentAssignment, UUID> {

    List<DepartmentAssignment> findByEmployeeIdInAndCancelledAtIsNullOrderByStartDate(Collection<UUID> employeeIds);
}
