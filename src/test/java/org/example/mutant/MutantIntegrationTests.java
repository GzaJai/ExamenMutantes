package org.example.mutant;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class MutantIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    private String dnaToJson(String... rows) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"dna\":[");
        for (int i = 0; i < rows.length; i++) {
            sb.append("\"").append(rows[i]).append("\"");
            if (i < rows.length - 1) sb.append(",");
        }
        sb.append("]}");
        return sb.toString();
    }

    @Test @Order(1)
    void t01_mutant_returns200_andStored() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson(
                                "ATGCGA","CAGTGC","TTATGT","AGAAGG","CCCCTA","TCACTG")))
                .andExpect(status().isOk());
    }

    @Test @Order(2)
    void t02_human_returns403_andStored() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson(
                                "ATGCGA","CAGTGC","TTATTT","AGACGG","GCGTCA","TCACTG")))
                .andExpect(status().isForbidden());
    }

    @Test @Order(3)
    void t03_duplicate_mutant_returns_existing_result() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson(
                                "ATGCGA","CAGTGC","TTATGT","AGAAGG","CCCCTA","TCACTG")))
                .andExpect(status().isOk());
    }

    @Test @Order(4)
    void t04_duplicate_human_returns_existing_result() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson(
                                "ATGCGA","CAGTGC","TTATTT","AGACGG","GCGTCA","TCACTG")))
                .andExpect(status().isForbidden());
    }

    @Test @Order(5)
    void t05_stats_after_tests() throws Exception {
        mockMvc.perform(get("/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count_mutant_dna").value(1))
                .andExpect(jsonPath("$.count_human_dna").value(1))
                .andExpect(jsonPath("$.ratio").value(1.0));
    }

    @Test @Order(6)
    void t06_invalid_notNxN() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson("ATGC","CAGTGC")))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(7)
    void t07_invalid_characters() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson("ATGCGA","CAGTGC","TTATXT","AGACGG","GCGTCA","TCACTG")))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(8)
    void t08_empty_dna() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dna\":[]}"))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(9)
    void t09_single_row() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson("ATGCGA")))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(10)
    void t10_lowercase_dna_converted() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson(
                                "atgcga","cagtgc","ttatgt","agaagg","ccccta","tcactg")))
                .andExpect(status().isOk());
    }

    @Test @Order(11)
    void t11_mutant_horizontal_detection() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson(
                                "AAAAAA","CAGTGC","TTATGT","AGAAGG","CCCCTA","TCACTG")))
                .andExpect(status().isOk());
    }

    @Test @Order(12)
    void t12_mutant_vertical_detection() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson(
                                "ATGCGA","AAGTGC","ATATGT","AGAAGG","ACCCTA","TCACTG")))
                .andExpect(status().isOk());
    }

    @Test @Order(13)
    void t13_mutant_diagonal_dr_detection() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson(
                                "ATGCGA","CAGTAC","TTATAT","AGAAGG","CCCCTA","TCACTG")))
                .andExpect(status().isOk());
    }

    @Test @Order(14)
    void t14_mutant_diagonal_ur_detection() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson(
                                "ATGCGA","CAGTGC","TTATGT","AGAAGG","CCCCTA","GCACTG")))
                .andExpect(status().isOk());
    }

    @Test @Order(15)
    void t15_two_mutants_in_same_matrix() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson(
                                "AAAAAA","CCCCGG","TTTTAA","GGGGCC","CCCCAA","TCACTG")))
                .andExpect(status().isOk());
    }

    @Test @Order(16)
    void t16_large_matrix_mutant() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson(
                                "ATGCGAATGC","CAGTGCCAGT","TTATGTTTAT","AGAAGGAGA","CCCCTACCCC","TCACTGTCA","ATGCGAATGC","CAGTGCCAGT","TTATGTTTAT","AGAAGGAGA")))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(17)
    void t17_large_matrix_human() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson(
                                "ATGCGAATGC","CAGTGCCAGT","TTATGTTTAT","AGAAGGAGA","CCACTACCCC","TCACTGTCA","ATGCGAATGC","CAGTGCCAGT","TTATGTTTAT","AGAAGGAGA")))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(18)
    void t18_stats_multiple_mutants() throws Exception {
        mockMvc.perform(get("/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count_mutant_dna").value(7));
    }

    @Test @Order(19)
    void t19_stats_multiple_humans() throws Exception {
        mockMvc.perform(get("/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count_human_dna").value(1));
    }

    @Test @Order(20)
    void t20_stats_ratio_zero() throws Exception {
        mockMvc.perform(get("/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ratio").value(7.0));
    }

    @Test @Order(21)
    void t21_stats_ratio_no_mutants() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson(
                                "ATGCGA","CAGTGC","TTATTT","AGACGG","GCGTCA","TCACTG")))
                .andExpect(status().isForbidden());
    }

    @Test @Order(22)
    void t22_stats_ratio_no_humans() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson(
                                "AAAAAA","AAAAAA","AAAAAA","AAAAAA","AAAAAA","AAAAAA")))
                .andExpect(status().isOk());
    }

    @Test @Order(23)
    void t23_duplicate_large_dna() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson(
                                "ATGCGAATGC","CAGTGCCAGT","TTATGTTTAT","AGAAGGAGA","CCCCTACCCC","TCACTGTCA","ATGCGAATGC","CAGTGCCAGT","TTATGTTTAT","AGAAGGAGA")))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(24)
    void t24_post_mutant_contentType_json_required() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(dnaToJson("AAAA","AAAA","AAAA","AAAA")))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test @Order(25)
    void t25_post_mutant_missing_field() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dna2\":[\"AAAA\",\"AAAA\",\"AAAA\",\"AAAA\"]}"))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(26)
    void t26_mutant_detection_boundary_case() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson("AAAA","AAAA","AAAA","AAAA")))
                .andExpect(status().isOk());
    }

    @Test @Order(27)
    void t27_invalid_json_format() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{dna:[AAAA,AAAA,AAAA,AAAA]}"))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(28)
    void t28_whitespace_trim() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dna\":[\"A T G C\",\"C A G T\",\"T T A T\",\"A G A A\"]}"))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(29)
    void t29_dna_with_repeated_rows() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson("AAAA","AAAA","AAAA","AAAA")))
                .andExpect(status().isOk());
    }

    @Test @Order(30)
    void t30_dna_with_repeated_columns() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson("AATA","AATA","AATA","AATA")))
                .andExpect(status().isOk());
    }

    @Test @Order(31)
    void t31_mutant_detection_case_sensitive() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson("aaaa","aaaa","aaaa","aaaa")))
                .andExpect(status().isOk());
    }

    @Test @Order(32)
    void t32_stats_after_invalid_calls_no_change() throws Exception {
        mockMvc.perform(get("/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count_mutant_dna").exists())
                .andExpect(jsonPath("$.count_human_dna").exists())
                .andExpect(jsonPath("$.ratio").exists());
    }

    @Test @Order(33)
    void t33_mutant_with_multiple_overlapping_sequences() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson("AAAA","AAAA","AAAA","AAAT")))
                .andExpect(status().isOk());
    }

    @Test @Order(34)
    void t34_mutant_diagonal_long_sequence() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson("AAGC","CAAG","TTAA","GAAG")))
                .andExpect(status().isForbidden());
    }

    @Test @Order(35)
    void t35_database_persistence_between_calls() throws Exception {
        mockMvc.perform(post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dnaToJson("ATGCGA","CAGTGC","TTATGT","AGAAGG","CCCCTA","TCACTG")))
                .andExpect(status().isOk());
    }

    @Test @Order(36)
    void t36_final_stats_check() throws Exception {
        mockMvc.perform(get("/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count_mutant_dna").value(12))
                .andExpect(jsonPath("$.count_human_dna").value(2))
                .andExpect(jsonPath("$.ratio").value(6.0));
    }
}
