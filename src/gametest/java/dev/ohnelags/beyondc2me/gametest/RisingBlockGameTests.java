package dev.ohnelags.beyondc2me.gametest;

import com.thebeyond.common.entity.RisingBlockEntity;
import dev.ohnelags.beyondc2me.BeyondC2meCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(BeyondC2meCompat.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RisingBlockGameTests {
    private RisingBlockGameTests() {
    }

    /** A RisingBlockEntity that is not added to the world; only used to call onGround(). */
    private static RisingBlockEntity rising(ServerLevel level, BlockPos at) {
        Entity e = BuiltInRegistries.ENTITY_TYPE
                .get(ResourceLocation.fromNamespaceAndPath("the_beyond", "rising_block"))
                .create(level);
        if (!(e instanceof RisingBlockEntity r)) {
            throw new IllegalStateException("the_beyond:rising_block missing, got " + e);
        }
        r.setPos(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        return r;
    }

    /** The core fix: onGround() above an unloaded chunk must not load that chunk. */
    @GameTest(template = "arena")
    public static void unloadedChunkIsNotLoaded(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos far = new BlockPos(1_000_000, 64, 1_000_000);
        h.assertFalse(level.hasChunkAt(far), "test chunk already loaded");
        boolean ground = rising(level, far).onGround();
        h.assertFalse(level.hasChunkAt(far.above()), "onGround() loaded the chunk");
        h.assertFalse(ground, "unloaded chunk must count as air");
        h.succeed();
    }

    /** Loaded chunks keep the original behaviour: a block above stops the rising block. */
    @GameTest(template = "arena")
    public static void blockAboveInLoadedChunk(GameTestHelper h) {
        BlockPos rel = new BlockPos(2, 2, 2);
        h.setBlock(rel.above(), Blocks.STONE);
        h.assertTrue(rising(h.getLevel(), h.absolutePos(rel)).onGround(), "stone above must count as ground");
        h.succeed();
    }

    @GameTest(template = "arena")
    public static void airAboveInLoadedChunk(GameTestHelper h) {
        BlockPos rel = new BlockPos(2, 2, 2);
        h.setBlock(rel.above(), Blocks.AIR);
        h.assertFalse(rising(h.getLevel(), h.absolutePos(rel)).onGround(), "air above must not count as ground");
        h.succeed();
    }
}
