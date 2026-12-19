package ular.client;

import ular.common.Board;

import java.util.Set;

/**
 * Menggambar papan ular tangga 10x10 di konsol (ASCII).
 * Baris atas berisi kotak 100 ke 91, baris bawah berisi 1 sampai 10
 * (arah zig-zag seperti papan asli).
 */
public final class AsciiBoard {

    private AsciiBoard() {
    }

    public static String render(int[] positions, String[] names, Board board) {
        Set<Integer> snakes = board.snakeHeads();
        Set<Integer> ladders = board.ladderBottoms();

        StringBuilder sb = new StringBuilder();
        sb.append("+-----------------------------------------------------------+\n");
        for (int r = 0; r < 10; r++) {
            int low = (9 - r) * 10 + 1;
            int high = (9 - r) * 10 + 10;
            StringBuilder row = new StringBuilder("| ");
            for (int c = 0; c < 10; c++) {
                int num = (r % 2 == 0) ? high - c : low + c;
                row.append(cell(num, positions, snakes, ladders));
                if (c < 9) {
                    row.append(' ');
                }
            }
            row.append(" |");
            sb.append(row).append('\n');
        }
        sb.append("+-----------------------------------------------------------+\n");
        sb.append("Keterangan: T = kaki tangga (naik), U = kepala ular (turun), ");
        sb.append("angka 1-4 = posisi pemain.\n");

        sb.append("Posisi: ");
        for (int i = 0; i < positions.length; i++) {
            if (names[i] == null || names[i].equals("-")) {
                continue;
            }
            sb.append("P").append(i + 1).append("=").append(names[i])
                    .append(" (kotak ").append(positions[i]).append(")  ");
        }
        sb.append('\n');
        return sb.toString();
    }

    private static String cell(int num, int[] positions, Set<Integer> snakes, Set<Integer> ladders) {
        String tag;
        if (snakes.contains(num)) {
            tag = "U";
        } else if (ladders.contains(num)) {
            tag = "T";
        } else {
            tag = " ";
        }
        StringBuilder tokens = new StringBuilder();
        for (int i = 0; i < positions.length; i++) {
            if (positions[i] == num) {
                tokens.append(i + 1);
            }
        }
        return String.format("%2d%-4s", num, tag + tokens);
    }
}
