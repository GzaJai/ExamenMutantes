package org.example.mutant;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class MutantRequest {

    @NotNull(message = "El campo 'dna' es obligatorio")
    @NotEmpty(message = "El campo 'dna' no puede estar vacío")
    private List<String> dna;
}
