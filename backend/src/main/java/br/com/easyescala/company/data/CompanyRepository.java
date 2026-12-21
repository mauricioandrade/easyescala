package br.com.easyescala.company.data;

import java.util.Collection;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CompanyRepository extends JpaRepository<Company, UUID> {

    boolean existsByCnpj(String cnpj);

    @Query("""
            select c from Company c
            where lower(c.legalName) like :text or lower(c.tradeName) like :text or c.cnpj like :cnpj
            """)
    Page<Company> search(String text, String cnpj, Pageable pageable);

    @Query("""
            select c from Company c
            where c.id in :ids
              and (lower(c.legalName) like :text or lower(c.tradeName) like :text or c.cnpj like :cnpj)
            """)
    Page<Company> searchWithin(Collection<UUID> ids, String text, String cnpj, Pageable pageable);
}
