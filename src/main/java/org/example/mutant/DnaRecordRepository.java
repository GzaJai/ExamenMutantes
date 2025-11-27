package org.example.mutant;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DnaRecordRepository extends JpaRepository<DnaRecord, Long> {
    Optional<DnaRecord> findByDnaHash(String hash);

    long countByIsMutantTrue();
    long countByIsMutantFalse();
}
