package com.rpg.caves.worldgen.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.EmptyPoolElement;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasBinding;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

import java.util.List;
import java.util.Optional;

public final class CaveJigsawStructure extends Structure {

    public static final MapCodec<CaveJigsawStructure> CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            Structure.settingsCodec(instance),
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(s -> s.startPool),
            Identifier.CODEC.optionalFieldOf("start_jigsaw_name").forGetter(s -> s.startJigsawName),
            Codec.intRange(0, 128).fieldOf("size").forGetter(s -> s.maxDepth),
            HeightProvider.CODEC.fieldOf("start_height").forGetter(s -> s.startHeight),
            Codec.BOOL.fieldOf("use_expansion_hack").forGetter(s -> s.useExpansionHack),
            Heightmap.Types.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter(s -> s.projectStartToHeightmap),
            JigsawStructure.MaxDistance.CODEC.fieldOf("max_distance_from_center").forGetter(s -> s.maxDistanceFromCenter),
            PoolAliasBinding.CODEC.listOf().optionalFieldOf("pool_aliases", List.of()).forGetter(s -> s.poolAliases),
            DimensionPadding.CODEC.optionalFieldOf("dimension_padding", JigsawStructure.DEFAULT_DIMENSION_PADDING).forGetter(s -> s.dimensionPadding),
            LiquidSettings.CODEC.optionalFieldOf("liquid_settings", JigsawStructure.DEFAULT_LIQUID_SETTINGS).forGetter(s -> s.liquidSettings),
            Codec.intRange(1, 64).optionalFieldOf("min_vertical_clearance", 6).forGetter(s -> s.minVerticalClearance),
            Codec.intRange(1, 32).optionalFieldOf("horizontal_clearance_radius", 5).forGetter(s -> s.horizontalClearanceRadius)
        ).apply(instance, CaveJigsawStructure::new)
    );

    private final Holder<StructureTemplatePool> startPool;
    private final Optional<Identifier> startJigsawName;
    private final int maxDepth;
    private final HeightProvider startHeight;
    private final boolean useExpansionHack;
    private final Optional<Heightmap.Types> projectStartToHeightmap;
    private final JigsawStructure.MaxDistance maxDistanceFromCenter;
    private final List<PoolAliasBinding> poolAliases;
    private final DimensionPadding dimensionPadding;
    private final LiquidSettings liquidSettings;
    private final int minVerticalClearance;
    private final int horizontalClearanceRadius;

    public CaveJigsawStructure(
        StructureSettings settings,
        Holder<StructureTemplatePool> startPool,
        Optional<Identifier> startJigsawName,
        int maxDepth,
        HeightProvider startHeight,
        boolean useExpansionHack,
        Optional<Heightmap.Types> projectStartToHeightmap,
        JigsawStructure.MaxDistance maxDistanceFromCenter,
        List<PoolAliasBinding> poolAliases,
        DimensionPadding dimensionPadding,
        LiquidSettings liquidSettings,
        int minVerticalClearance,
        int horizontalClearanceRadius
    ) {
        super(settings);
        this.startPool = startPool;
        this.startJigsawName = startJigsawName;
        this.maxDepth = maxDepth;
        this.startHeight = startHeight;
        this.useExpansionHack = useExpansionHack;
        this.projectStartToHeightmap = projectStartToHeightmap;
        this.maxDistanceFromCenter = maxDistanceFromCenter;
        this.poolAliases = poolAliases;
        this.dimensionPadding = dimensionPadding;
        this.liquidSettings = liquidSettings;
        this.minVerticalClearance = minVerticalClearance;
        this.horizontalClearanceRadius = horizontalClearanceRadius;
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunkPos = context.chunkPos();

        int[][] candidates = {
            {chunkPos.getMinBlockX() + 8, chunkPos.getMinBlockZ() + 8},
            {chunkPos.getMinBlockX() + 5, chunkPos.getMinBlockZ() + 5},
            {chunkPos.getMinBlockX() + 11, chunkPos.getMinBlockZ() + 5},
            {chunkPos.getMinBlockX() + 5, chunkPos.getMinBlockZ() + 11},
            {chunkPos.getMinBlockX() + 11, chunkPos.getMinBlockZ() + 11}
        };

        int minY = Math.max(context.heightAccessor().getMinY() + 8, -52);
        int maxY = Math.min(context.heightAccessor().getMaxY() - 10, 15);

        int sampledTargetY = this.startHeight.sample(
            context.random(),
            new WorldGenerationContext(context.chunkGenerator(), context.heightAccessor())
        );

        BlockPos bestPos = null;
        int bestScore = -1;

        int rad = this.horizontalClearanceRadius;
        int diag = Math.max(2, (int) (rad * 0.7071));

        int[][] surroundingOffsets = {
            {rad, 0},
            {-rad, 0},
            {0, rad},
            {0, -rad},
            {diag, diag},
            {-diag, -diag},
            {diag, -diag},
            {-diag, diag}
        };

        for (int[] point : candidates) {
            int x = point[0];
            int z = point[1];
            NoiseColumn centerCol = context.chunkGenerator().getBaseColumn(x, z, context.heightAccessor(), context.randomState());

            // Scan for a cave floor inside open cave air
            for (int y = minY + 1; y <= maxY; y++) {
                BlockState floor = centerCol.getBlock(y - 1);
                if (floor.isAir() || !floor.getFluidState().isEmpty()) {
                    continue;
                }

                // Vertical air clearance above floor
                int verticalAir = 0;
                while (y + verticalAir <= maxY && centerCol.getBlock(y + verticalAir).isAir()) {
                    verticalAir++;
                }

                if (verticalAir < this.minVerticalClearance) {
                    continue;
                }

                Holder<Biome> biome = context.biomeResolver().getNoiseBiome(
                    QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z)
                );
                if (!context.validBiome().test(biome)) {
                    continue;
                }

                // Check horizontal clearance at waist and head heights
                int checkH1 = y + 1;
                int checkH2 = y + Math.min(3, verticalAir / 2);

                int surroundingAirCount = 0;
                for (int[] surr : surroundingOffsets) {
                    NoiseColumn surrCol = context.chunkGenerator().getBaseColumn(x + surr[0], z + surr[1], context.heightAccessor(), context.randomState());
                    if (surrCol.getBlock(checkH1).isAir() && surrCol.getBlock(checkH2).isAir()) {
                        surroundingAirCount++;
                    }
                }

                // Require at least 5 of the 8 surrounding points to be open cave air (>= 62% chamber clearance)
                if (surroundingAirCount >= 5) {
                    int score = verticalAir * 4 + surroundingAirCount * 6 - Math.abs(y - sampledTargetY);
                    if (score > bestScore) {
                        bestScore = score;
                        bestPos = new BlockPos(x, y, z);
                    }
                }
            }
        }

        if (bestPos == null) {
            return Optional.empty();
        }

        // For single-piece cave structures without a custom jigsaw anchor, center the piece squarely in the cavern
        if (this.startJigsawName.isEmpty() && this.maxDepth <= 1 && this.poolAliases.isEmpty()) {
            StructurePoolElement element = this.startPool.value().getRandomTemplate(context.random());
            if (element == EmptyPoolElement.INSTANCE) {
                return Optional.empty();
            }

            Rotation rotation = Rotation.getRandom(context.random());
            BoundingBox rawBB = element.getBoundingBox(context.structureTemplateManager(), BlockPos.ZERO, rotation);

            int midX = (rawBB.minX() + rawBB.maxX()) / 2;
            int midZ = (rawBB.minZ() + rawBB.maxZ()) / 2;

            int startX = bestPos.getX() - midX;
            int startZ = bestPos.getZ() - midZ;
            int startY = bestPos.getY() - element.getGroundLevelDelta();

            BlockPos placePos = new BlockPos(startX, startY, startZ);
            BoundingBox finalBB = element.getBoundingBox(context.structureTemplateManager(), placePos, rotation);

            if (finalBB.minY() < context.heightAccessor().getMinY() + 1 || finalBB.maxY() > context.heightAccessor().getMaxY() - 1) {
                return Optional.empty();
            }

            PoolElementStructurePiece piece = new PoolElementStructurePiece(
                context.structureTemplateManager(),
                element,
                placePos,
                element.getGroundLevelDelta(),
                rotation,
                finalBB,
                this.liquidSettings
            );

            return Optional.of(new GenerationStub(bestPos, piecesBuilder -> piecesBuilder.addPiece(piece)));
        }

        // Fallback for multi-piece / recursive jigsaw structures
        PoolAliasLookup poolAliasLookup = PoolAliasLookup.create(this.poolAliases, bestPos, context.seed());
        return JigsawPlacement.addPieces(
            context,
            this.startPool,
            this.startJigsawName,
            this.maxDepth,
            bestPos,
            this.useExpansionHack,
            this.projectStartToHeightmap,
            this.maxDistanceFromCenter,
            poolAliasLookup,
            this.dimensionPadding,
            this.liquidSettings
        );
    }

    @Override
    public StructureType<?> type() {
        return ModStructureTypes.CAVE_JIGSAW;
    }
}
