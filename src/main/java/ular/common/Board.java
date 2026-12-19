package ular.common;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Model papan ular tangga: 100 kotak.
 * Kaki tangga menaikkan posisi, kepala ular menurunkan posisi.
 * Dipakai bersama oleh server (logika permainan) dan klien (gambar papan ASCII).
 */
public class Board {

    private final Map<Integer, Integer> snakes = new HashMap<>();
    private final Map<Integer, Integer> ladders = new HashMap<>();

    public Board() {
        // Tangga: dari kaki (bawah) ke ujung (atas)
        ladders.put(1, 38);
        ladders.put(4, 14);
        ladders.put(9, 31);
        ladders.put(21, 42);
        ladders.put(28, 84);
        ladders.put(36, 44);
        ladders.put(51, 67);
        ladders.put(71, 91);
        ladders.put(80, 100);

        // Ular: dari kepala (atas) ke ekor (bawah)
        snakes.put(16, 6);
        snakes.put(47, 26);
        snakes.put(49, 11);
        snakes.put(56, 53);
        snakes.put(62, 19);
        snakes.put(64, 60);
        snakes.put(87, 24);
        snakes.put(93, 73);
        snakes.put(95, 75);
        snakes.put(98, 78);
    }

    /** Kotak tujuan setelah terkena ular/tangga; jika tidak ada, kembali nomor yang sama. */
    public int destination(int cell) {
        if (snakes.containsKey(cell)) {
            return snakes.get(cell);
        }
        if (ladders.containsKey(cell)) {
            return ladders.get(cell);
        }
        return cell;
    }

    public boolean hasSnake(int cell) {
        return snakes.containsKey(cell);
    }

    public boolean hasLadder(int cell) {
        return ladders.containsKey(cell);
    }

    public Set<Integer> snakeHeads() {
        return Collections.unmodifiableSet(snakes.keySet());
    }

    public Set<Integer> ladderBottoms() {
        return Collections.unmodifiableSet(ladders.keySet());
    }

    public Map<Integer, Integer> snakes() {
        return Collections.unmodifiableMap(snakes);
    }

    public Map<Integer, Integer> ladders() {
        return Collections.unmodifiableMap(ladders);
    }
}
