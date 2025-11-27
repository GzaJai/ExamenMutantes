package org.example.mutant;

import java.util.List;

public class MutantDetectorDebug {

    private static final int SEQ_LEN = 4;

    public static void main(String[] args) {
        List<String> dna = List.of(
                "ATGCGA",
                "CAGTGC",
                "TTATTT",
                "AGAAGG",
                "CCACTA",
                "TCACTG"
        );

        MutantDetectorDebug d = new MutantDetectorDebug();
        boolean isMutant = d.isMutantAndLog(dna);
        System.out.println("RESULT: isMutant = " + isMutant);
    }

    public boolean isMutantAndLog(List<String> dna) {
        if (dna == null || dna.isEmpty()) return false;
        int n = dna.size();

        // validaciones
        for (String row : dna) {
            if (row == null || row.length() != n) {
                throw new IllegalArgumentException("La matriz debe ser NxN.");
            }
            if (!row.toUpperCase().matches("[ATCG]+")) {
                throw new IllegalArgumentException("ADN inválido, solo A,T,C,G.");
            }
        }
        if (n < SEQ_LEN) return false;

        char[][] m = toMatrixUpper(dna);

        // imprime matriz
        System.out.println("Matrix:");
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) System.out.print(m[i][j] + " ");
            System.out.println();
        }
        System.out.println();

        int sequences = 0;

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                char ch = m[i][j];

                // HORIZONTAL →
                if (j <= n - SEQ_LEN && isStartHorizontal(m, i, j, ch)) {
                    if (check(m, i, j, 0, 1, ch)) {
                        sequences++;
                        logSequence("HORIZONTAL", ch, i, j);
                        if (sequences >= 2) return true;
                    }
                }

                // VERTICAL ↓
                if (i <= n - SEQ_LEN && isStartVertical(m, i, j, ch)) {
                    if (check(m, i, j, 1, 0, ch)) {
                        sequences++;
                        logSequence("VERTICAL", ch, i, j);
                        if (sequences >= 2) return true;
                    }
                }

                // DIAGONAL ↘
                if (i <= n - SEQ_LEN && j <= n - SEQ_LEN && isStartDiagRight(m, i, j, ch)) {
                    if (check(m, i, j, 1, 1, ch)) {
                        sequences++;
                        logSequence("DIAG_DR", ch, i, j);
                        if (sequences >= 2) return true;
                    }
                }

                // DIAGONAL ↗
                if (i >= SEQ_LEN - 1 && j <= n - SEQ_LEN && isStartDiagLeft(m, i, j, ch)) {
                    if (check(m, i, j, -1, 1, ch)) {
                        sequences++;
                        logSequence("DIAG_UR", ch, i, j);
                        if (sequences >= 2) return true;
                    }
                }
            }
        }

        System.out.println("Total sequences found: " + sequences);
        return sequences >= 2;
    }

    private char[][] toMatrixUpper(List<String> dna) {
        int n = dna.size();
        char[][] m = new char[n][n];
        for (int i = 0; i < n; i++) {
            m[i] = dna.get(i).toUpperCase().toCharArray();
        }
        return m;
    }

    private boolean isStartHorizontal(char[][] m, int r, int c, char ch) {
        return c == 0 || m[r][c - 1] != ch;
    }

    private boolean isStartVertical(char[][] m, int r, int c, char ch) {
        return r == 0 || m[r - 1][c] != ch;
    }

    private boolean isStartDiagRight(char[][] m, int r, int c, char ch) {
        return (r == 0 || c == 0 || m[r - 1][c - 1] != ch);
    }

    private boolean isStartDiagLeft(char[][] m, int r, int c, char ch) {
        return (r == m.length - 1 || c == 0 || m[r + 1][c - 1] != ch);
    }

    private boolean check(char[][] m, int r, int c, int dr, int dc, char ch) {
        for (int k = 1; k < SEQ_LEN; k++) {
            int nr = r + dr * k;
            int nc = c + dc * k;
            if (nr < 0 || nr >= m.length || nc < 0 || nc >= m.length) return false;
            if (m[nr][nc] != ch) return false;
        }
        return true;
    }

    private void logSequence(String dir, char ch, int r, int c) {
        // imprime la secuencia completa encontrada
        StringBuilder sb = new StringBuilder();
        sb.append(dir).append(" start=").append("(").append(r).append(",").append(c).append(") char=").append(ch).append(" -> ");
        for (int k = 0; k < SEQ_LEN; k++) {
            sb.append(ch);
        }
        System.out.println(sb.toString());
    }
}
