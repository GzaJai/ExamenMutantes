package org.example.mutant;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class MutantController {

    private final MutantService service;

    @PostMapping(value = "mutant")
    public ResponseEntity<String> mutant(@Valid @RequestBody MutantRequest request) {

        boolean mutant = service.isMutant(request.getDna());

        if (mutant) {
            return ResponseEntity.ok().build();
        } else  {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @GetMapping(value = "stats")
    public ResponseEntity<StatsResponse> status() {
        return ResponseEntity.ok(service.getStats());
    }

}
