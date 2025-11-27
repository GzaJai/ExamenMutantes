package org.example.mutant;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MutantService {

    private final DnaRecordRepository repository;
    private final MutantDetector mutantDetector;

    public boolean isMutant(List<String> dna) {
        String hash = DnaHashUtil.generateHash(dna);

        var existing = repository.findByDnaHash(hash);
        if (existing.isPresent()) {
            return existing.get().isMutant();
        }

        boolean mutant = mutantDetector.isMutant(dna);

        DnaRecord record = DnaRecord.builder()
                .dnaHash(hash)
                .isMutant(mutant)
                .verificationDate(LocalDate.now())
                .build();

        repository.save(record);

        return mutant;
    }

    public StatsResponse getStats() {
        long mutants = repository.countByIsMutantTrue();
        long humans = repository.countByIsMutantFalse();
        return new StatsResponse(mutants, humans);
    }

}
