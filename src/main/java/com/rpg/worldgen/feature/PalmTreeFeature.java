package com.rpg.worldgen.feature;

import com.mojang.serialization.MapCodec;
import com.rpg.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class PalmTreeFeature implements Feature {

    public static final PalmTreeFeature INSTANCE = new PalmTreeFeature();
    public static final MapCodec<PalmTreeFeature> CODEC = MapCodec.unit(() -> INSTANCE);

    public enum PalmArchetype {
        CURVED_NATURAL,   // Curvatura suave y orgánica hacia una dirección (~60%)
        STRAIGHT_NATURAL, // Tronco vertical esbelto clásico (~40%)
        COMPACT_CAVE      // Compacta y baja para cavernas subterráneas (100% en cuevas)
    }

    public PalmTreeFeature() {
    }

    @Override
    public MapCodec<? extends Feature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        int y0 = origin.getY();
        if (y0 < level.getMinY() + 5 || y0 > level.getMaxY() - 30) {
            return false;
        }

        if (!level.getFluidState(origin).isEmpty()) {
            return false;
        }

        BlockState groundBelow = level.getBlockState(origin.below());
        if (!isSolidTerrain(groundBelow)) {
            return false;
        }

        // 1. Detección de entorno: Cueva vs Superficie
        boolean isCave = level.getBiome(origin).is(com.rpg.caves.worldgen.DesertCaveGeneration.DESERT_CAVE_BIOME) || origin.getY() < 50;

        // 2. Control de distancia entre árboles: En generación natural no pueden estar apiñadas (mínimo 6 bloques)
        boolean isNaturalWorldGen = !(level instanceof net.minecraft.server.level.ServerLevel);
        if (isNaturalWorldGen && isAnotherPalmNear(level, origin, 6)) {
            return false;
        }

        PalmArchetype archetype;
        int height;

        if (isCave) {
            // EN CUEVAS: Las palmeras son bajas y compactas (5 a 7 bloques)
            archetype = PalmArchetype.COMPACT_CAVE;
            height = 5 + random.nextInt(3); // 5 a 7 bloques
        } else {
            // EN SUPERFICIE: Formas naturales clásicas
            if (random.nextFloat() < 0.60f) {
                archetype = PalmArchetype.CURVED_NATURAL;
                height = 10 + random.nextInt(4); // 10 a 13 bloques
            } else {
                archetype = PalmArchetype.STRAIGHT_NATURAL;
                height = 9 + random.nextInt(4);  // 9 a 12 bloques
            }
        }

        // 3. Comprobación de espacio vertical estricto ANTES de colocar cualquier bloque en el mundo
        // Si no hay suficiente altura (ej. techo de cueva bajo), cancelamos limpiamente sin dejar troncos mutilados.
        int requiredHeight = height + (isCave ? 2 : 3);
        for (int dy = 1; dy <= requiredHeight; dy++) {
            if (!isReplaceable(level, origin.above(dy))) {
                return false;
            }
        }

        Set<BlockPos> woodPositions = new HashSet<>();
        Set<BlockPos> leavesPositions = new HashSet<>();

        // 4. Base del tronco asegurada en origin (sustituye sapling y erradica troncos flotantes)
        level.setBlock(origin, ModBlocks.PALM_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y), 3);
        woodPositions.add(origin);

        // 5. Enraizamiento hacia abajo en desniveles o bordes
        generateBaseRoots(level, origin, woodPositions);

        // 6. Generación del tronco según arquetipo natural
        BlockPos crownPos = switch (archetype) {
            case CURVED_NATURAL -> generateNaturalCurvedTrunk(level, origin, height, random, woodPositions);
            case STRAIGHT_NATURAL -> generateNaturalStraightTrunk(level, origin, height, woodPositions);
            case COMPACT_CAVE -> generateCompactTrunk(level, origin, height, random, woodPositions);
        };

        // 7. Generación de copa con frondas continuas en caras cardinales
        generateCanopy(level, crownPos, archetype, isCave, random, woodPositions, leavesPositions);

        // 8. Colocación de hojas con validación BFS para evitar cualquier decadencia prematura
        finalizeLeaves(level, woodPositions, leavesPositions);

        return true;
    }

    private void generateBaseRoots(WorldGenLevel level, BlockPos origin, Set<BlockPos> woodPositions) {
        for (int ox = -1; ox <= 1; ox++) {
            for (int oz = -1; oz <= 1; oz++) {
                if (Math.abs(ox) + Math.abs(oz) == 1) {
                    BlockPos p = origin.offset(ox, 0, oz);
                    for (int dy = -1; dy >= -3; dy--) {
                        BlockPos down = p.above(dy);
                        BlockState st = level.getBlockState(down);
                        if (canReplaceForRoot(st)) {
                            level.setBlock(down, ModBlocks.PALM_LOG.defaultBlockState(), 3);
                            woodPositions.add(down);
                        } else {
                            break;
                        }
                    }
                }
            }
        }
    }

    /**
     * Palmera con curvatura natural suave y orgánica (10 a 13 bloques, ~60%):
     * Tronco que asciende con una ligera inclinación fluida hacia una dirección,
     * sin giros bruscos, saltos horizontales ni ángulos extraños.
     */
    private BlockPos generateNaturalCurvedTrunk(
        WorldGenLevel level,
        BlockPos origin,
        int height,
        RandomSource random,
        Set<BlockPos> woodPositions
    ) {
        Direction leanDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);

        BlockPos current = origin;

        // Base vertical firme de 2 bloques
        current = current.above();
        placeLog(level, current, Direction.Axis.Y, woodPositions);

        // Curvatura suave: avanza 1 bloque hacia leanDir cada leanInterval
        // Desplazamiento horizontal total de solo 2 a 3 bloques en todo el tronco
        int leanInterval = Math.max(2, (height - 2) / 3);

        for (int y = 2; y < height - 2; y++) {
            if (y % leanInterval == 0) {
                current = current.relative(leanDir).above();
            } else {
                current = current.above();
            }
            placeLog(level, current, Direction.Axis.Y, woodPositions);
        }

        // Remate de 2 bloques de Palm Crown
        BlockPos crown1 = current.above();
        placeCrown(level, crown1, woodPositions);
        BlockPos crown2 = crown1.above();
        placeCrown(level, crown2, woodPositions);

        return crown2;
    }

    /**
     * Palmera recta natural clásica (9 a 12 bloques, ~40%):
     * Tronco vertical majestuoso, ideal para oasis o playas abiertas.
     */
    private BlockPos generateNaturalStraightTrunk(
        WorldGenLevel level,
        BlockPos origin,
        int height,
        Set<BlockPos> woodPositions
    ) {
        BlockPos current = origin;

        for (int y = 1; y < height - 2; y++) {
            current = current.above();
            placeLog(level, current, Direction.Axis.Y, woodPositions);
        }

        BlockPos crown1 = current.above();
        placeCrown(level, crown1, woodPositions);
        BlockPos crown2 = crown1.above();
        placeCrown(level, crown2, woodPositions);

        return crown2;
    }

    /**
     * Palmera compacta para cavernas subterráneas (5 a 7 bloques):
     * Proporciones reducidas que armonizan con techos y espacios cavernosos.
     */
    private BlockPos generateCompactTrunk(
        WorldGenLevel level,
        BlockPos origin,
        int height,
        RandomSource random,
        Set<BlockPos> woodPositions
    ) {
        Direction leanDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos current = origin;

        for (int y = 1; y < height - 2; y++) {
            if (y == 2 && random.nextBoolean()) {
                current = current.relative(leanDir).above();
            } else {
                current = current.above();
            }
            placeLog(level, current, Direction.Axis.Y, woodPositions);
        }

        BlockPos crown1 = current.above();
        placeCrown(level, crown1, woodPositions);
        BlockPos crown2 = crown1.above();
        placeCrown(level, crown2, woodPositions);

        return crown2;
    }

    /**
     * Construcción de copa tropical con conectividad estricta de caras cardinales:
     * Cada bloque de hoja comparte una cara (X, Y o Z) con su predecesor,
     * garantizando que la distancia Manhattan máxima sea <= 6 desde el núcleo de madera.
     */
    private void generateCanopy(
        WorldGenLevel level,
        BlockPos crownPos,
        PalmArchetype archetype,
        boolean isCave,
        RandomSource random,
        Set<BlockPos> woodPositions,
        Set<BlockPos> leavesPositions
    ) {
        // Cúpula central superior (conectada con la cara superior de crownPos)
        leavesPositions.add(crownPos.above(1));
        if (!isCave) {
            leavesPositions.add(crownPos.above(2));
        }

        int reach = isCave ? 2 : 3;

        // 1. Frondas cardinales (Norte, Sur, Este, Oeste)
        for (Direction d : Direction.Plane.HORIZONTAL) {
            // Núcleo contiguo a crownPos (cara horizontal) -> Distancia 1
            leavesPositions.add(crownPos.relative(d));
            // Hojas colgantes debajo del núcleo -> Distancia 2
            leavesPositions.add(crownPos.relative(d).below(1));

            // Elevación de arco (comparte cara Y con el núcleo) -> Distancia 2
            leavesPositions.add(crownPos.relative(d).above(1));

            // Extensión de arco en radio 2 (comparte cara horizontal con radio 1 arriba) -> Distancia 3
            leavesPositions.add(crownPos.relative(d, 2).above(1));
            // Relleno debajo de radio 2 para puente vertical -> Distancia 2 o 3
            leavesPositions.add(crownPos.relative(d, 2));

            // Extensión en radio 3 para superficie
            if (reach >= 3) {
                leavesPositions.add(crownPos.relative(d, 3));
                leavesPositions.add(crownPos.relative(d, 3).below(1));
            }
        }

        // 2. Frondas diagonales (NE, NO, SE, SO) con puentes cardinales
        int[][] diags = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
        for (int[] diag : diags) {
            int dx = diag[0];
            int dz = diag[1];

            // Núcleo diagonal (conectado por las hojas cardinales adyacentes)
            leavesPositions.add(crownPos.offset(dx, 0, dz));
            leavesPositions.add(crownPos.offset(dx, 1, dz));

            // Puente en radio 2: colocar paso intermedio para que no sea salto puramente diagonal
            leavesPositions.add(crownPos.offset(dx * 2, 0, dz));
            leavesPositions.add(crownPos.offset(dx, 0, dz * 2));

            // Extensión diagonal en radio 2
            leavesPositions.add(crownPos.offset(dx * 2, 0, dz * 2));
            // Caída diagonal (comparte cara Y con radio 2)
            leavesPositions.add(crownPos.offset(dx * 2, -1, dz * 2));

            if (reach >= 3) {
                leavesPositions.add(crownPos.offset(dx * 2, -2, dz * 2));
            }
        }
    }

    /**
     * Algoritmo de propagación BFS estricto:
     * Calcula la distancia Manhattan real a través de caras compartidas desde los bloques de madera.
     * Solo coloca hojas con distancia <= 6, asignando el valor exacto de LeavesBlock.DISTANCE.
     * En cuevas, las hojas se adaptan al entorno rocoso sin ser impedidas ni provocar cancelaciones.
     */
    private void finalizeLeaves(WorldGenLevel level, Set<BlockPos> woodPositions, Set<BlockPos> leavesPositions) {
        Map<BlockPos, Integer> calculatedDistances = new HashMap<>();
        Queue<BlockPos> queue = new ArrayDeque<>();

        // Inicializar BFS desde todos los bloques de tronco y corona (distancia 0)
        for (BlockPos wood : woodPositions) {
            calculatedDistances.put(wood, 0);
            queue.add(wood);
        }

        while (!queue.isEmpty()) {
            BlockPos current = queue.poll();
            int currentDist = calculatedDistances.get(current);

            if (currentDist >= 6) {
                continue;
            }

            for (Direction dir : Direction.values()) {
                BlockPos neighbor = current.relative(dir);
                if (leavesPositions.contains(neighbor) && !calculatedDistances.containsKey(neighbor)) {
                    calculatedDistances.put(neighbor, currentDist + 1);
                    queue.add(neighbor);
                }
            }
        }

        // Colocar únicamente las hojas que tengan una ruta contigua válida hacia la madera (distancia <= 6)
        for (BlockPos leafPos : leavesPositions) {
            if (woodPositions.contains(leafPos)) {
                continue;
            }

            Integer dist = calculatedDistances.get(leafPos);
            if (dist != null && dist <= 6 && isReplaceable(level, leafPos)) {
                BlockState leafState = ModBlocks.PALM_LEAVES.defaultBlockState()
                    .setValue(LeavesBlock.DISTANCE, dist)
                    .setValue(LeavesBlock.PERSISTENT, false);
                level.setBlock(leafPos, leafState, 3);
            }
        }
    }

    private static void placeLog(WorldGenLevel level, BlockPos pos, Direction.Axis axis, Set<BlockPos> woodPositions) {
        if (isReplaceable(level, pos) || woodPositions.isEmpty()) {
            level.setBlock(pos, ModBlocks.PALM_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis), 3);
            woodPositions.add(pos);
        }
    }

    private static void placeCrown(WorldGenLevel level, BlockPos pos, Set<BlockPos> woodPositions) {
        if (isReplaceable(level, pos)) {
            level.setBlock(pos, ModBlocks.PALM_CROWN.defaultBlockState(), 3);
            woodPositions.add(pos);
        }
    }

    public static boolean isReplaceable(LevelSimulatedReader level, BlockPos pos) {
        return level.isStateAtPosition(pos, state ->
            state.isAir() ||
            state.canBeReplaced() ||
            state.is(BlockTags.REPLACEABLE_BY_TREES) ||
            state.is(BlockTags.LEAVES) ||
            state.is(BlockTags.FLOWERS) ||
            state.is(BlockTags.SAPLINGS) ||
            state.is(ModBlocks.PALM_SAPLING)
        );
    }

    private static boolean isSolidTerrain(BlockState state) {
        return state.is(BlockTags.DIRT) ||
               state.is(BlockTags.SAND) ||
               state.is(BlockTags.BASE_STONE_OVERWORLD) ||
               state.is(BlockTags.TERRACOTTA) ||
               state.is(Blocks.MUD) ||
               state.is(Blocks.GRAVEL) ||
               state.is(Blocks.PACKED_MUD) ||
               state.is(Blocks.MUD_BRICKS) ||
               state.is(ModBlocks.WET_SAND) ||
               state.is(ModBlocks.LIMESTONE);
    }

    private static boolean canReplaceForRoot(BlockState state) {
        return state.isAir() ||
               state.canBeReplaced() ||
               state.is(BlockTags.REPLACEABLE_BY_TREES) ||
               state.is(BlockTags.LEAVES) ||
               state.is(BlockTags.FLOWERS) ||
               state.is(BlockTags.SAPLINGS) ||
               !state.getFluidState().isEmpty();
    }

    private static boolean isAnotherPalmNear(WorldGenLevel level, BlockPos origin, int radius) {
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();
        int rSq = radius * radius;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx == 0 && dz == 0) continue;
                if (dx * dx + dz * dz <= rSq) {
                    for (int dy = -4; dy <= 8; dy++) {
                        mpos.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                        BlockState state = level.getBlockState(mpos);
                        if (state.is(ModBlocks.PALM_LOG) || state.is(ModBlocks.PALM_CROWN)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
}
