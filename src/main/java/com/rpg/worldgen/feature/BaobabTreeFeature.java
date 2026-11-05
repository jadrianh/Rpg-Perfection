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

import java.util.HashSet;
import java.util.Set;

public class BaobabTreeFeature implements Feature {

    public static final BaobabTreeFeature INSTANCE = new BaobabTreeFeature();
    public static final MapCodec<BaobabTreeFeature> CODEC = MapCodec.unit(() -> INSTANCE);

    public enum Archetype {
        MONUMENTAL_TALL,
        SQUAT_BELLY
    }

    private static final int TYPE_L_SHAPE = 0;
    private static final int TYPE_DIAGONAL_STEP = 1;
    private static final int TYPE_Y_FORK = 2;

    public BaobabTreeFeature() {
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
        if (!isSolidTerrain(groundBelow) && !groundBelow.is(Blocks.DIRT) && !groundBelow.is(Blocks.GRASS_BLOCK)) {
            return false;
        }

        Archetype archetype = random.nextFloat() < 0.55f ? Archetype.MONUMENTAL_TALL : Archetype.SQUAT_BELLY;

        // Limite estricto de altura: normales/altos maximo 22 bloques, chatos entre 10 y 13 bloques
        int height;
        if (archetype == Archetype.MONUMENTAL_TALL) {
            height = 17 + random.nextInt(6); // 17 a 22 bloques de altura
        } else {
            height = 10 + random.nextInt(4); // 10 a 13 bloques de altura
        }

        // Validacion de espacio vertical libre para el fuste principal
        for (int dy = 1; dy <= Math.min(height + 2, 22); dy++) {
            if (!isReplaceable(level, origin.above(dy))) {
                return false;
            }
        }

        Set<BlockPos> woodPositions = new HashSet<>();
        Set<BlockPos> leavesPositions = new HashSet<>();

        // 1. Enraizamiento adaptativo y prevencion de arboles flotantes en pendientes
        generateSlopeRoots(level, origin, woodPositions);

        // 2. Generacion del tronco y arquitectura de ramas
        if (archetype == Archetype.MONUMENTAL_TALL) {
            generateMonumentalTall(level, origin, height, random, woodPositions, leavesPositions);
        } else {
            generateSquatBelly(level, origin, height, random, woodPositions, leavesPositions);
        }

        // 3. Colocacion de follaje en las copas de ramas con calculo de distancia
        finalizeLeaves(level, woodPositions, leavesPositions);

        return true;
    }

    private void generateSlopeRoots(WorldGenLevel level, BlockPos origin, Set<BlockPos> woodPositions) {
        int cx = origin.getX();
        int cz = origin.getZ();

        // Escaneo de toda la base 5x5 (distSq <= 5) y patas de contrafuerte (distSq <= 9)
        for (int ox = -3; ox <= 3; ox++) {
            for (int oz = -3; oz <= 3; oz++) {
                int distSq = ox * ox + oz * oz;
                if (distSq > 9) {
                    continue;
                }

                if (distSq <= 5) {
                    for (int dy = -1; dy >= -12; dy--) {
                        BlockPos p = new BlockPos(cx + ox, origin.getY() + dy, cz + oz);
                        BlockState current = level.getBlockState(p);

                        if (isSolidTerrain(current)) {
                            if (current.is(Blocks.GRASS_BLOCK)) {
                                level.setBlock(p, Blocks.DIRT.defaultBlockState(), 3);
                            }
                            break;
                        }

                        if (canReplaceForRoot(current)) {
                            level.setBlock(p, ModBlocks.BAOBAB_WOOD.defaultBlockState(), 3);
                            woodPositions.add(p);
                        } else {
                            break;
                        }
                    }
                } else {
                    // Contrafuertes exteriores en suelo solido
                    BlockPos p = new BlockPos(cx + ox, origin.getY(), cz + oz);
                    BlockPos below = p.below();
                    if (isSolidTerrain(level.getBlockState(below)) && canReplaceForRoot(level.getBlockState(p))) {
                        level.setBlock(p, ModBlocks.BAOBAB_WOOD.defaultBlockState(), 3);
                        woodPositions.add(p);
                        if (level.getBlockState(below).is(Blocks.GRASS_BLOCK)) {
                            level.setBlock(below, Blocks.DIRT.defaultBlockState(), 3);
                        }
                    }
                }
            }
        }
    }

    private void generateMonumentalTall(
        WorldGenLevel level,
        BlockPos origin,
        int height,
        RandomSource random,
        Set<BlockPos> woodPositions,
        Set<BlockPos> leavesPositions
    ) {
        int cx = origin.getX();
        int cz = origin.getZ();
        int y0 = origin.getY();

        // 1. Alturas verticales organicas diferenciadas para las 4 crestas medias cardinales (rondando la mitad del arbol)
        int halfH = height / 2; // Aproximadamente 8 a 11 bloques de altura vertical
        int ridgeNorth = halfH + random.nextInt(3) - 1;
        int ridgeSouth = halfH + random.nextInt(3) - 1;
        int ridgeWest = halfH + random.nextInt(3) - 1;
        int ridgeEast = halfH + random.nextInt(3) - 1;

        // 2. Alturas organicas variadas en el eje Y para las 4 esquinas de la pata de elefante acampanada
        int cornerNW = 1 + random.nextInt(3); // y = 1 a 3
        int cornerNE = 1 + random.nextInt(3);
        int cornerSW = 1 + random.nextInt(3);
        int cornerSE = 1 + random.nextInt(3);

        // 3. Generacion vertical del fuste
        for (int y = 0; y < height; y++) {
            for (int ox = -2; ox <= 2; ox++) {
                for (int oz = -2; oz <= 2; oz++) {
                    int distSq = ox * ox + oz * oz;
                    boolean placeBlock = false;
                    boolean isLog = false;

                    // Columna neta 3x3 constante (ox y oz entre -1 y 1)
                    if (distSq <= 2) {
                        placeBlock = true;
                        // En el fuste 3x3 se usa baobab_log vertical para preservar la corteza nativa continua
                        isLog = (y >= 1 && y < height - 1);
                    }
                    // Bloques medios en cada cara del arbol 3x3 que ascienden hasta rondar la mitad de la altura
                    else if (distSq == 4) {
                        if (ox == 0 && oz == -2 && y < ridgeNorth) {
                            placeBlock = true;
                            isLog = (y < ridgeNorth - 1);
                        } else if (ox == 0 && oz == 2 && y < ridgeSouth) {
                            placeBlock = true;
                            isLog = (y < ridgeSouth - 1);
                        } else if (ox == -2 && oz == 0 && y < ridgeWest) {
                            placeBlock = true;
                            isLog = (y < ridgeWest - 1);
                        } else if (ox == 2 && oz == 0 && y < ridgeEast) {
                            placeBlock = true;
                            isLog = (y < ridgeEast - 1);
                        } else if (y == height - 2) {
                            // Collar ensanchado previo a la coronacion
                            placeBlock = true;
                            isLog = false;
                        }
                    }
                    // Esquinas acampanadas de la base con variacion vertical organica (distSq == 5)
                    else if (distSq == 5) {
                        if (ox < 0 && oz < 0 && y < cornerNW) {
                            placeBlock = true;
                        } else if (ox > 0 && oz < 0 && y < cornerNE) {
                            placeBlock = true;
                        } else if (ox < 0 && oz > 0 && y < cornerSW) {
                            placeBlock = true;
                        } else if (ox > 0 && oz > 0 && y < cornerSE) {
                            placeBlock = true;
                        }
                    }

                    if (placeBlock) {
                        BlockPos p = new BlockPos(cx + ox, y0 + y, cz + oz);
                        if (isReplaceable(level, p) || level.getBlockState(p).is(ModBlocks.BAOBAB_WOOD)) {
                            BlockState state = isLog
                                ? ModBlocks.BAOBAB_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y)
                                : ModBlocks.BAOBAB_WOOD.defaultBlockState();
                            level.setBlock(p, state, 3);
                            woodPositions.add(p);
                        }
                    }
                }
            }
        }

        // Contrafuertes exteriores a nivel de suelo (y = 0 y rampa y = 1)
        int[][] outerFeet = {{0, -3}, {0, 3}, {-3, 0}, {3, 0}};
        for (int[] foot : outerFeet) {
            BlockPos footPos = new BlockPos(cx + foot[0], y0, cz + foot[1]);
            if (isSolidTerrain(level.getBlockState(footPos.below())) && canReplaceForRoot(level.getBlockState(footPos))) {
                level.setBlock(footPos, ModBlocks.BAOBAB_WOOD.defaultBlockState(), 3);
                woodPositions.add(footPos);
                if (random.nextBoolean()) {
                    BlockPos aboveFoot = footPos.above();
                    if (canReplaceForRoot(level.getBlockState(aboveFoot))) {
                        level.setBlock(aboveFoot, ModBlocks.BAOBAB_WOOD.defaultBlockState(), 3);
                        woodPositions.add(aboveFoot);
                    }
                }
            }
        }

        int crownY = y0 + height;

        // 5 a 6 ramas gnarled de 3 a 4 bloques con codos en L
        int branchCount = 5 + random.nextInt(2);
        double angleStep = (2.0 * Math.PI) / branchCount;
        double baseAngle = random.nextFloat() * (2.0 * Math.PI);

        for (int i = 0; i < branchCount; i++) {
            double angle = baseAngle + i * angleStep + (random.nextFloat() - 0.5) * 0.22;
            int type = i % 3;
            generateEquilibratedBranch(level, cx, crownY, cz, angle, type, random, woodPositions, leavesPositions, 2.4, 1.4);
        }

        // Remate central ligero de hojas sobre la corona
        placeFoliagePad(level, cx, crownY + 1, cz, 1.8, 1.1, random, woodPositions, leavesPositions);
    }

    private void generateSquatBelly(
        WorldGenLevel level,
        BlockPos origin,
        int height,
        RandomSource random,
        Set<BlockPos> woodPositions,
        Set<BlockPos> leavesPositions
    ) {
        int cx = origin.getX();
        int cz = origin.getZ();
        int y0 = origin.getY();

        // Tronco chato y bien gordito (vientre esférico y bulboso 5x5 en todas las direcciones)
        int bellyTop = height - 3;

        for (int y = 0; y < height; y++) {
            int maxDistSq;
            if (y == 0) {
                maxDistSq = 5; // Base 5x5 redondeada
            } else if (y <= bellyTop) {
                // Vientre abultado y gordo en el medio
                int midY = bellyTop / 2;
                if (Math.abs(y - midY) <= 1) {
                    maxDistSq = 8; // Bulbo maximo 5x5 pleno (25 bloques en cruz cuadrada)
                } else {
                    maxDistSq = 5; // 21 bloques redondeados
                }
            } else if (y == height - 2) {
                maxDistSq = 4; // Cuello superior (13 bloques)
            } else {
                maxDistSq = 2; // Cima en 3x3 neto (9 bloques)
            }

            for (int ox = -2; ox <= 2; ox++) {
                for (int oz = -2; oz <= 2; oz++) {
                    int distSq = ox * ox + oz * oz;
                    if (distSq <= maxDistSq) {
                        BlockPos p = new BlockPos(cx + ox, y0 + y, cz + oz);
                        if (isReplaceable(level, p) || level.getBlockState(p).is(ModBlocks.BAOBAB_WOOD)) {
                            BlockState state = (distSq == 0 || (distSq <= 2 && y == height - 1))
                                ? ModBlocks.BAOBAB_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y)
                                : ModBlocks.BAOBAB_WOOD.defaultBlockState();
                            level.setBlock(p, state, 3);
                            woodPositions.add(p);
                        }
                    }
                }
            }
        }

        int crownY = y0 + height;

        // 6 ramas abiertas que proyectan las copas en paraguas a 3 o 4 bloques del tronco
        int branchCount = 6;
        double angleStep = (2.0 * Math.PI) / branchCount;
        double baseAngle = random.nextFloat() * (2.0 * Math.PI);

        for (int i = 0; i < branchCount; i++) {
            double angle = baseAngle + i * angleStep + (random.nextFloat() - 0.5) * 0.2;
            int type = (i % 2 == 0) ? TYPE_L_SHAPE : TYPE_DIAGONAL_STEP;
            generateEquilibratedBranch(level, cx, crownY, cz, angle, type, random, woodPositions, leavesPositions, 2.6, 1.4);
        }

        // Centro ligero
        placeFoliagePad(level, cx, crownY + 1, cz, 2.0, 1.1, random, woodPositions, leavesPositions);
    }

    private void generateEquilibratedBranch(
        WorldGenLevel level,
        int startX,
        int startY,
        int startZ,
        double angle,
        int branchType,
        RandomSource random,
        Set<BlockPos> woodPositions,
        Set<BlockPos> leavesPositions,
        double padRxz,
        double padRy
    ) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);

        if (branchType == TYPE_L_SHAPE) {
            // Rama en forma de L: se extiende 3 bloques hacia afuera y gira en codo vertical hacia arriba
            int x1 = (int) Math.round(startX + cos * 1.2);
            int z1 = (int) Math.round(startZ + sin * 1.2);
            placeWoodIfReplaceable(level, new BlockPos(x1, startY, z1), woodPositions);
            placeWoodIfReplaceable(level, new BlockPos(x1, startY - 1, z1), woodPositions); // refuerzo de grosor

            int x2 = (int) Math.round(startX + cos * 2.3);
            int z2 = (int) Math.round(startZ + sin * 2.3);
            placeWoodIfReplaceable(level, new BlockPos(x2, startY, z2), woodPositions);

            int x3 = (int) Math.round(startX + cos * 3.5);
            int z3 = (int) Math.round(startZ + sin * 3.5);
            placeWoodIfReplaceable(level, new BlockPos(x3, startY, z3), woodPositions);

            // Codo en L vertical hacia arriba
            int yUp = startY + 1;
            placeWoodIfReplaceable(level, new BlockPos(x3, yUp, z3), woodPositions);
            if (random.nextBoolean()) {
                yUp++;
                placeWoodIfReplaceable(level, new BlockPos(x3, yUp, z3), woodPositions);
            }

            // Las hojas se concentran en el extremo y codo de la rama
            placeFoliagePad(level, x3, yUp, z3, padRxz, padRy, random, woodPositions, leavesPositions);

        } else if (branchType == TYPE_DIAGONAL_STEP) {
            // Rama diagonal escalonada (3 a 4 bloques de alcance)
            int x1 = (int) Math.round(startX + cos * 1.2);
            int z1 = (int) Math.round(startZ + sin * 1.2);
            placeWoodIfReplaceable(level, new BlockPos(x1, startY, z1), woodPositions);
            placeWoodIfReplaceable(level, new BlockPos(x1, startY - 1, z1), woodPositions);

            int x2 = (int) Math.round(startX + cos * 2.2);
            int z2 = (int) Math.round(startZ + sin * 2.2);
            int y2 = startY + 1;
            placeWoodIfReplaceable(level, new BlockPos(x2, y2, z2), woodPositions);

            int x3 = (int) Math.round(startX + cos * 3.2);
            int z3 = (int) Math.round(startZ + sin * 3.2);
            placeWoodIfReplaceable(level, new BlockPos(x3, y2, z3), woodPositions);

            int x4 = (int) Math.round(startX + cos * 4.0);
            int z4 = (int) Math.round(startZ + sin * 4.0);
            int y4 = y2 + (random.nextBoolean() ? 1 : 0);
            placeWoodIfReplaceable(level, new BlockPos(x4, y4, z4), woodPositions);

            placeFoliagePad(level, x4, y4, z4, padRxz, padRy, random, woodPositions, leavesPositions);

        } else {
            // Rama con bifurcacion en horquilla (Y-fork) de 3 a 4 bloques
            int x1 = (int) Math.round(startX + cos * 1.2);
            int z1 = (int) Math.round(startZ + sin * 1.2);
            placeWoodIfReplaceable(level, new BlockPos(x1, startY, z1), woodPositions);
            placeWoodIfReplaceable(level, new BlockPos(x1, startY - 1, z1), woodPositions);

            int x2 = (int) Math.round(startX + cos * 2.2);
            int z2 = (int) Math.round(startZ + sin * 2.2);
            int y2 = startY + 1;
            placeWoodIfReplaceable(level, new BlockPos(x2, y2, z2), woodPositions);

            // Brazo A de la horquilla
            double angleA = angle - 0.38;
            int xA = (int) Math.round(x2 + Math.cos(angleA) * 1.6);
            int zA = (int) Math.round(z2 + Math.sin(angleA) * 1.6);
            int yA = y2 + (random.nextBoolean() ? 1 : 0);
            placeWoodIfReplaceable(level, new BlockPos(xA, yA, zA), woodPositions);
            placeFoliagePad(level, xA, yA, zA, padRxz * 0.9, padRy, random, woodPositions, leavesPositions);

            // Brazo B de la horquilla
            double angleB = angle + 0.38;
            int xB = (int) Math.round(x2 + Math.cos(angleB) * 1.6);
            int zB = (int) Math.round(z2 + Math.sin(angleB) * 1.6);
            int yB = y2 + (random.nextBoolean() ? 1 : 0);
            placeWoodIfReplaceable(level, new BlockPos(xB, yB, zB), woodPositions);
            placeFoliagePad(level, xB, yB, zB, padRxz * 0.9, padRy, random, woodPositions, leavesPositions);
        }
    }

    private void placeFoliagePad(
        WorldGenLevel level,
        int centerX,
        int centerY,
        int centerZ,
        double rxz,
        double ry,
        RandomSource random,
        Set<BlockPos> woodPositions,
        Set<BlockPos> leavesPositions
    ) {
        int maxR = (int) Math.ceil(rxz);
        int maxRy = (int) Math.ceil(ry);
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();

        for (int ox = -maxR; ox <= maxR; ox++) {
            for (int oz = -maxR; oz <= maxR; oz++) {
                double dHorizSq = ox * ox + oz * oz;
                if (dHorizSq > rxz * rxz) {
                    continue;
                }

                for (int dy = -maxRy; dy <= maxRy; dy++) {
                    double normDist = dHorizSq / (rxz * rxz) + ((double) (dy * dy)) / (ry * ry);
                    if (normDist > 1.0) {
                        continue;
                    }

                    // Densidad natural en bordes exteriores
                    if (normDist > 0.72 && random.nextFloat() < 0.22f) {
                        continue;
                    }

                    mpos.set(centerX + ox, centerY + dy, centerZ + oz);
                    if (woodPositions.contains(mpos)) {
                        continue;
                    }

                    if (isReplaceable(level, mpos)) {
                        leavesPositions.add(mpos.immutable());
                    }
                }
            }
        }
    }

    private void finalizeLeaves(WorldGenLevel level, Set<BlockPos> woodPositions, Set<BlockPos> leavesPositions) {
        for (BlockPos leafPos : leavesPositions) {
            if (woodPositions.contains(leafPos)) {
                continue;
            }

            int minWoodDist = 7;
            for (BlockPos woodPos : woodPositions) {
                int d = Math.max(
                    Math.abs(leafPos.getX() - woodPos.getX()),
                    Math.max(Math.abs(leafPos.getY() - woodPos.getY()), Math.abs(leafPos.getZ() - woodPos.getZ()))
                );
                if (d < minWoodDist) {
                    minWoodDist = d;
                    if (minWoodDist <= 1) {
                        break;
                    }
                }
            }

            BlockState leafState = ModBlocks.BAOBAB_LEAVES.defaultBlockState()
                .setValue(LeavesBlock.DISTANCE, Math.max(1, Math.min(minWoodDist, 7)))
                .setValue(LeavesBlock.PERSISTENT, false);
            level.setBlock(leafPos, leafState, 3);
        }
    }

    private static void placeWoodIfReplaceable(WorldGenLevel level, BlockPos pos, Set<BlockPos> woodPositions) {
        if (isReplaceable(level, pos)) {
            level.setBlock(pos, ModBlocks.BAOBAB_WOOD.defaultBlockState(), 3);
            woodPositions.add(pos);
        }
    }

    public static boolean isReplaceable(LevelSimulatedReader level, BlockPos pos) {
        return level.isStateAtPosition(pos, state ->
            state.isAir() ||
            state.is(BlockTags.REPLACEABLE_BY_TREES) ||
            state.is(BlockTags.LEAVES) ||
            state.is(BlockTags.FLOWERS) ||
            state.is(BlockTags.SAPLINGS)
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
               state.is(Blocks.MUD_BRICKS);
    }

    private static boolean canReplaceForRoot(BlockState state) {
        return state.isAir() ||
               state.is(BlockTags.REPLACEABLE_BY_TREES) ||
               state.is(BlockTags.LEAVES) ||
               state.is(BlockTags.FLOWERS) ||
               state.is(BlockTags.SAPLINGS) ||
               !state.getFluidState().isEmpty();
    }
}
