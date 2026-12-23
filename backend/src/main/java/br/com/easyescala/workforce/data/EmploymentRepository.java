package br.com.easyescala.workforce.data;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmploymentRepository extends JpaRepository<Employment, UUID> {

    List<Employment> findByEmployeeIdInOrderByAdmissionDate(Collection<UUID> employeeIds);

    Optional<Employment> findFirstByEmployeeIdOrderByAdmissionDateDesc(UUID employeeId);

    @Query("""
            select m from Employment m
            where m.companyId = :companyId and (m.dismissalDate is null or m.dismissalDate >= :from)
            """)
    List<Employment> findNotDismissedBefore(@Param("companyId") UUID companyId, @Param("from") LocalDate from);

    @Query("""
            select distinct new br.com.easyescala.workforce.data.EmploymentChange(m.companyId, m.employeeId)
            from Employment m where m.dismissalDate between :from and :to
            """)
    List<EmploymentChange> findDismissedBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("""
            select distinct new br.com.easyescala.workforce.data.EmploymentChange(m.companyId, m.employeeId)
            from Employment m where m.admissionDate between :from and :to
            """)
    List<EmploymentChange> findAdmittedBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("""
            select count(distinct m.employeeId) from Employment m
            where m.companyId = :companyId and m.admissionDate <= :date
              and (m.dismissalDate is null or m.dismissalDate >= :date)
            """)
    long countActiveOn(@Param("companyId") UUID companyId, @Param("date") LocalDate date);
}
