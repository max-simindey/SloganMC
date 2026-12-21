package ru.themixray.mainplugin.minigames.landio;

import org.bukkit.Material;

import java.util.*;

public class FillAlgorithm {
    private List<LandBlock> filling;
    private List<LandBlock> drawing;
    private HashSet<LandBlock> changed;
    private List<Material> skip;
    private int minX, maxX, minZ, maxZ;
    private Material figure_type;
    private boolean invalid_fill;

    // Конструктор класса
    public FillAlgorithm(Material figure_type,
                         List<LandBlock> filling,
                         List<LandBlock> drawing,
                         List<Material> skip) {
        this.filling = filling;
        this.drawing = drawing;
        this.skip = skip;
        findBoundaries();
        this.changed = new HashSet<>();
        this.figure_type = figure_type;
        this.invalid_fill = false;
    }

    // Метод для определения начальной точки и запуска заливки
    public List<LandBlock> fill() {
        LandBlock startBlock = findStartBlock();
        if (startBlock != null) {
            fillRecursively(startBlock);
            if (!invalid_fill && !changed.isEmpty()) {
                for (LandBlock b:changed)
                    b.setType(figure_type);
                return changed.stream().toList();
            }
        }
        return null;
    }

    // Метод для нахождения начального блока
    public LandBlock findStartBlock() {
        for (LandBlock b:drawing) {
            List<LandBlock> s = new ArrayList<>();
            s.add(b.add(0,1));
            s.add(b.add(1,0));
            s.add(b.add(0,-1));
            s.add(b.add(-1,0));
            for (LandBlock block:s) {
                if (block.getType() != figure_type && isInsideFigure(block)) {
                    return block;
                }
            }
        }
        return null;
    }

    // Метод проверки находится ли блок внутри фигуры
    public boolean isInsideFigure(LandBlock block) {
        // Проверяем наличие красного блока в каждом направлении
        return checkDirection(block, 1, 0) && checkDirection(block, -1, 0)
                && checkDirection(block, 0, 1) && checkDirection(block, 0, -1);
    }

    // Метод для проверки наличия красного блока в определенном направлении
    private boolean checkDirection(LandBlock start, int dx, int dz) {
        for (int i = 1; i <= Math.max(maxX - minX, maxZ - minZ); i++) {
            LandBlock block = new LandBlock(start.x + i * dx, start.z + i * dz);
            if (block.getType().equals(figure_type)) {
                return true;
            }
            if (block.x < minX || block.x > maxX || block.z < minZ || block.z > maxZ) {
                break;
            }
        }
        return false;
    }

    public boolean insideBoundaries(int x, int z) {
        return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
    }

    // Рекурсивная функция для заливки
    private void fillRecursively(LandBlock startBlock) {
        Queue<LandBlock> queue = new LinkedList<>();
        queue.add(startBlock);

        HashSet<List<Integer>> changedSet = new HashSet<>();

        while (!queue.isEmpty() && !invalid_fill) {
            LandBlock block = queue.poll();

            if (insideBoundaries(block.x,block.z)) {
                if (!changedSet.contains(List.of(block.x,block.z))) {
                    Material type = block.getType();
                    if (!type.equals(figure_type) && !skip.contains(type)) {
                        changed.add(block);
                        changedSet.add(List.of(block.x, block.z));

                        for (int dx = -1; dx <= 1; dx += 2)
                            queue.add(block.add(dx, 0));
                        for (int dz = -1; dz <= 1; dz += 2)
                            queue.add(block.add(0, dz));
                    }
                }
            } else {
                invalid_fill = true;
            }
        }
    }

    // Метод для определения границ заливки
    private void findBoundaries() {
        minX = Integer.MAX_VALUE;
        minZ = Integer.MAX_VALUE;
        maxX = Integer.MIN_VALUE;
        maxZ = Integer.MIN_VALUE;

        // Определяем минимальные и максимальные координаты по X и Z
        for (LandBlock block : filling) {
            minX = Math.min(minX, block.x);
            minZ = Math.min(minZ, block.z);
            maxX = Math.max(maxX, block.x);
            maxZ = Math.max(maxZ, block.z);
        }
    }

    private final static int[] dx = {-1, 1, 0, 0};
    private final static int[] dz = {0, 0, -1, 1};

    public static List<List<LandBlock>> separateFigures(List<LandBlock> blocks) {
        Map<LandBlock, Boolean> visited = new HashMap<>();
        blocks.forEach(block -> visited.put(block, false));

        Set<LandBlock> blockSet = new HashSet<>(blocks); // Используем HashSet для ускорения поиска
        List<List<LandBlock>> figures = new ArrayList<>();

        for (LandBlock block : blocks) {
            if (!visited.get(block)) {
                List<LandBlock> figure = new ArrayList<>();
                dfs(block, visited, figure, blockSet);
                figures.add(figure);
            }
        }
        return figures;
    }

    private static void dfs(LandBlock current,
                            Map<LandBlock, Boolean> visited,
                            List<LandBlock> figure,
                            Set<LandBlock> blockSet) {
        visited.put(current, true);
        figure.add(current);

        for (int i = 0; i < 4; i++) {
            LandBlock adjacent = new LandBlock(current.x + dx[i], current.z + dz[i]);
            if (!visited.getOrDefault(adjacent, true) && blockSet.contains(adjacent)) {
                dfs(adjacent, visited, figure, blockSet);
            }
        }
    }
}