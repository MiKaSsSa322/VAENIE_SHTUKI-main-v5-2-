package com.frontiermilitary.worldgen.bp;

import static com.frontiermilitary.worldgen.bp.P.*;
import static com.frontiermilitary.worldgen.bp.Bld.*;

/**
 * Бункер: наземный блокгауз → лестница → верхний уровень (пол y=-8: коридор, казарма, штаб, склад)
 * → вторая лестница из казармы → нижний разгромленный зал боеприпасов (пол y=-16, глубина ~17 блоков).
 */
public final class Under {
    private Under() {}

    public static final int W = 21, D = 25;

    private static void room(Gen g, int x1, int z1, int x2, int z2, boolean solid) {
        if (solid) {
            g.fill(x1 - 1, -8, z1 - 1, x2 + 1, -3, z2 + 1, CONC);
        } else {
            g.fill(x1, -7, z1, x2, -4, z2, Gen.AIR);
            g.fill(x1, -8, z1, x2, -8, z2, TILE);
        }
    }

    public static void bunker(Gen g) {
        int[][] rooms = {
                {9, 5, 11, 14},   // коридор
                {1, 6, 7, 13},    // казарма
                {13, 6, 19, 13},  // штаб
                {5, 1, 15, 3}     // склад
        };
        // ---------- оболочки (сплошной бетон)
        for (int i = 0; i < 7; i++) {
            int z = 21 - i, y = -1 - i;
            g.fill(8, y - 1, z, 12, y + 3, z, CONC);
        }
        for (int[] r : rooms) {
            room(g, r[0], r[1], r[2], r[3], true);
        }
        g.fill(1, -16, 10, 20, -11, 23, CONC); // нижний зал
        // ---------- полости
        for (int i = 0; i < 7; i++) {
            int z = 21 - i, y = -1 - i;
            g.fill(9, y + 1, z, 11, y + 2, z, Gen.AIR);
            g.fill(9, y, z, 11, y, z, stairs("minecraft:stone_brick_stairs", "north"));
            g.fill(9, y - 1, z, 11, y - 1, z, CONC);
        }
        for (int[] r : rooms) {
            room(g, r[0], r[1], r[2], r[3], false);
        }
        g.fill(2, -15, 11, 19, -12, 22, Gen.AIR);
        g.fillMix(2, -16, 11, 19, -16, 22, new String[]{TILE, "minecraft:cracked_stone_bricks", GRAVEL, "minecraft:cobblestone"},
                new int[]{6, 2, 2, 1}, 91);
        // ---------- вторая лестница (казарма → нижний зал), спуск на юг
        for (int i = 0; i < 8; i++) {
            int z = 6 + i, y = -8 - i;
            g.fill(6, y + 1, z, 7, y + 2, z, Gen.AIR);
            if (y + 3 <= -9) {
                g.fill(5, y - 1, z, 5, y + 3, z, CONC);
                g.fill(8, y - 1, z, 8, y + 3, z, CONC);
                g.fill(6, y + 3, z, 7, y + 3, z, CONC);
            } else {
                g.fill(5, y - 1, z, 5, -9, z, CONC);
                g.fill(8, y - 1, z, 8, -9, z, CONC);
            }
            g.fill(6, y, z, 7, y, z, stairs("minecraft:stone_brick_stairs", "south"));
            g.fill(6, y - 1, z, 7, y - 1, z, CONC);
        }
        g.fill(8, -7, 9, 8, -5, 10, Gen.AIR);   // в казарму
        g.fill(12, -7, 9, 12, -5, 10, Gen.AIR); // в штаб
        g.fill(9, -7, 4, 11, -5, 4, Gen.AIR);   // в склад
        g.door(8, -7, 9, "minecraft:iron_door", "east", "left");
        // перила люка-лестницы
        g.fill(5, -7, 7, 5, -6, 13, "minecraft:iron_bars");

        // аварийный выход
        g.fill(15, -3, 1, 15, -1, 1, Gen.AIR);
        g.fill(15, -7, 1, 15, -1, 1, "minecraft:ladder[facing=south]");
        g.fill(14, -3, 0, 16, -1, 0, CONC);
        g.fill(14, -3, 1, 14, -1, 2, CONC);
        g.fill(16, -3, 1, 16, -1, 2, CONC);
        g.fill(15, -3, 2, 15, -1, 2, CONC);
        g.set(15, 0, 1, "minecraft:iron_trapdoor[facing=south,half=bottom,open=false]");
        g.fill(14, 1, 0, 16, 1, 0, SAND);
        g.set(14, 1, 1, SAND);
        g.set(16, 1, 1, SAND);

        // ---------- верхний уровень: освещение и обстановка
        for (int z = 6; z <= 13; z += 4) {
            lampCeil(g, 10, -4, z);
        }
        // казарма: раскладушки (по 2 блока) у западной стены
        for (int z = 6; z <= 12; z += 2) {
            cot(g, 1, -7, z, "east");
        }
        locker(g, 3, -7, 6, "east");
        locker(g, 3, -7, 12, "east");
        table(g, 3, -7, 9);
        chair(g, 3, -7, 10, "north");
        chair(g, 4, -7, 9, "west");
        g.chest(4, -7, 13, "north", LOOT_BARRACKS);
        lampCeil(g, 3, -4, 9);
        sign(g, 6, -6, 5, "south"); // «спуск вниз»
        // штаб
        mapTable(g, 15, -7, 6, "south");
        mapTable(g, 16, -7, 6, "south");
        radio(g, 19, -7, 7, "west");
        radio(g, 19, -7, 8, "west");
        chair(g, 15, -7, 8, "north");
        chair(g, 16, -7, 8, "north");
        bench(g, 19, -7, 12, "west");
        locker(g, 13, -7, 12, "east");
        g.chest(18, -7, 12, "west", LOOT_ARMORY);
        lampCeil(g, 16, -4, 9);
        // склад
        for (int x = 5; x <= 8; x++) {
            crates(g, x, -7, 1, 3, 71);
        }
        crates(g, 12, -7, 1, 2, 72);
        crates(g, 13, -7, 1, 3, 73);
        g.set(14, -7, 3, DRUM);
        g.set(13, -7, 3, DRUM);
        g.chest(6, -7, 3, "south", LOOT_SUPPLY);
        g.chest(7, -7, 3, "south", LOOT_ARMORY);
        g.set(10, -7, 1, "frontiermilitary:field_generator[fuel=2,stage=0,facing=south]");
        g.node(10, -7, 1);
        g.set(11, -7, 1, "frontiermilitary:floodlight[facing=south,lit=false]");
        g.node(11, -7, 1);
        lampCeil(g, 7, -4, 2);
        lampCeil(g, 13, -4, 2);

        // ---------- нижний зал: разгромленный склад боеприпасов
        ruinedHall(g);

        // ---------- наземный блокгауз 7x7 (x 7..13, z 18..24)
        int x1 = 7, z1 = 18, x2 = 13, z2 = 24;
        g.foundation(x1, z1, x2, z2, -1, 10, "minecraft:dirt");
        g.fill(x1, 0, z1, x2, 0, z2, TILE);
        g.fill(x1, 1, z1, x2, 6, z2, Gen.AIR);
        g.walls(x1, 1, z1, x2, 4, z2, CONC);
        g.fill(x1, 5, z1, x2, 5, z2, HULL);
        g.fill(x1 + 1, 6, z1 + 1, x2 - 1, 6, z2 - 1, SAND);
        g.fill(x1 + 2, 6, z1 + 2, x2 - 2, 6, z2 - 2, Gen.AIR);
        g.fill(9, 0, 20, 11, 0, 21, Gen.AIR);
        for (int i = 0; i < 2; i++) {
            g.fill(9, -1 - i, 21 - i, 11, -1 - i, 21 - i, stairs("minecraft:stone_brick_stairs", "north"));
        }
        g.fill(10, 1, z2, 10, 3, z2, Gen.AIR);
        door(g, 10, 1, z2, "south", true);
        g.set(9, 2, z2 + 1, "minecraft:stone_button[face=wall,facing=south]");
        g.set(11, 2, z2 + 1, "minecraft:stone_button[face=wall,facing=south]");
        g.set(9, 2, z2 - 1, "minecraft:stone_button[face=wall,facing=north]");
        g.fill(x1 + 1, 2, z1, x1 + 2, 3, z1, AGLASS);
        g.fill(x2 - 2, 2, z1, x2 - 1, 3, z1, AGLASS);
        g.fill(x1, 2, 21, x1, 3, 22, AGLASS);
        g.fill(x2, 2, 21, x2, 3, 22, AGLASS);
        lampCeil(g, 10, 4, 22);
        locker(g, 8, 1, 19, "south");
        chair(g, 12, 1, 22, "west");
        table(g, 12, 1, 21);
        sign(g, 8, 2, z2 + 1, "south");
        g.fill(5, 1, 26, 6, 1, 26, SAND);
        g.fill(14, 1, 26, 15, 1, 26, SAND);
    }

    /** Зал x 2..19, z 11..22, пол y=-16, потолок y=-11 (проход со ступеней в x 6..7). Беспорядок — позиционный хэш. */
    private static void ruinedHall(Gen g) {
        final int Y = -15;
        // колонны (часть обрушена)
        for (int x : new int[]{5, 9, 13, 17}) {
            for (int z : new int[]{15, 19}) {
                int top = g.chance(x, 0, z, 0.35, 5) ? 1 : 4;
                g.fill(x, Y, z, x, Y + top - 1, z, CONC);
                if (top == 1) {
                    g.set(x + 1, Y, z, GRAVEL);
                    g.set(x, Y + 1, z, "minecraft:cobweb");
                }
            }
        }
        // пробоины в потолке, трещины в стенах
        for (int x = 2; x <= 19; x++) {
            for (int z = 11; z <= 22; z++) {
                if (x >= 5 && x <= 8 && z <= 14) {
                    continue; // спуск
                }
                if (g.chance(x, -12, z, 0.07, 11)) {
                    g.set(x, -12, z, Gen.AIR);
                }
                boolean edge = x == 2 || x == 19 || z == 22;
                if (edge && g.chance(x, -14, z, 0.35, 12)) {
                    g.set(x, g.chance(x, -13, z, 0.5, 13) ? -14 : -13, z, "minecraft:cracked_stone_bricks");
                }
                // завалы и разбросанные ящики
                if (z <= 14 && x >= 5 && x <= 8) {
                    continue;
                }
                double h = g.hash(g.wx(x, z), 7, g.wz(x, z), 14);
                if (h < 0.10) {
                    g.set(x, Y, z, h < 0.05 ? GRAVEL : "minecraft:cobblestone");
                    if (h < 0.025) {
                        g.set(x, Y + 1, z, GRAVEL);
                    }
                } else if (h < 0.20) {
                    g.set(x, Y, z, g.chance(x, Y, z, 0.5, 15) ? AMMO : SUPPLY);
                    if (h < 0.14) {
                        g.set(x, Y + 1, z, g.chance(x, Y + 1, z, 0.5, 16) ? SUPPLY : AMMO);
                    }
                } else if (h < 0.215) {
                    g.set(x, Y, z, "minecraft:tnt");
                } else if (h < 0.23) {
                    g.set(x, Y, z, "minecraft:cobweb");
                }
            }
        }
        // углы в паутине
        for (int[] c : new int[][]{{2, 11}, {19, 11}, {2, 22}, {19, 22}}) {
            g.set(c[0], -12, c[1], "minecraft:cobweb");
            g.set(c[0], -13, c[1], "minecraft:cobweb");
        }
        // стеллаж вдоль дальней стены: полные и разбитые стопки
        for (int x = 3; x <= 18; x++) {
            int hgt = 1 + (x * 7) % 4;
            if (g.chance(x, 0, 22, 0.25, 17)) {
                continue;
            }
            for (int y = 0; y < hgt; y++) {
                g.set(x, Y + y, 22, (x + y) % 3 == 0 ? SUPPLY : AMMO);
            }
        }
        // сундуки с военным лутом среди завалов
        g.chest(3, Y, 12, "east", LOOT_ARMORY);
        g.chest(18, Y, 12, "west", LOOT_ARMORY);
        g.chest(18, Y, 17, "west", LOOT_ARMORY);
        g.chest(3, Y, 20, "east", LOOT_SUPPLY);
        g.chest(10, Y, 21, "north", LOOT_ARMORY);
        // редкие лампы, остальное во тьме
        g.set(14, -12, 15, LAMP_DOWN);
        g.set(10, -12, 20, LAMP_DOWN);
        g.set(4, -12, 18, LAMP_DOWN);
        sign(g, 9, -14, 11, "south");
        // у подножия лестницы
        g.set(9, Y, 12, SAND);
        g.set(9, Y, 13, SAND);
    }
}
