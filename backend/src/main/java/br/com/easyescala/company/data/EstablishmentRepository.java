package br.com.easyescala.company.data;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstablishmentRepository extends JpaRepository<Establishment, UUID> {
}
