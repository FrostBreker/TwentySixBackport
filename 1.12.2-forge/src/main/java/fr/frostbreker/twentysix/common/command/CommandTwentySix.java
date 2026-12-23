package fr.frostbreker.twentysix.common.command;

import fr.frostbreker.twentysix.common.worldgen.CaveGeneration;
import fr.frostbreker.twentysix.wildernessbound.worldgen.AbandonedCamp;
import fr.frostbreker.twentysix.wildernessbound.worldgen.DappledForest;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import javax.annotation.Nullable;

/** /twentysix locate: finds the places of the mod, as this version has no locate command for them. */
public class CommandTwentySix extends CommandBase {
    private static final String[] PLACES = {"abandoned_camp", "sulfur_caves", "ice_caves", "dappled_forest"};

    @Override
    public String getName() {
        return "twentysix";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/twentysix locate <abandoned_camp|sulfur_caves|ice_caves|dappled_forest>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos pos) {
        return args.length == 1 ? getListOfStringsMatchingLastWord(args, "locate")
                : args.length == 2 ? getListOfStringsMatchingLastWord(args, PLACES) : Collections.emptyList();
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length != 2 || !"locate".equals(args[0])) {
            throw new WrongUsageException(this.getUsage(sender));
        }
        World level = sender.getEntityWorld();
        BlockPos from = sender.getPosition();
        BlockPos found = switch (args[1]) {
            case "abandoned_camp" -> AbandonedCamp.locate(level, from);
            case "sulfur_caves" -> cave(from, p -> CaveGeneration.isSulfur(level, level.getSeed(), p));
            case "ice_caves" -> cave(from, p -> CaveGeneration.isIce(level, level.getSeed(), p));
            case "dappled_forest" -> level.getBiomeProvider().findBiomePosition(from.getX(), from.getZ(), 6400, Collections.singletonList(DappledForest.DAPPLED_FOREST.get()), new Random(0L));
            default -> throw new WrongUsageException(this.getUsage(sender));
        };
        sender.sendMessage(new TextComponentString(found == null ? args[1] + ": not found nearby"
                : args[1] + ": " + found.getX() + " " + found.getY() + " " + found.getZ()));
    }

    /** Squares of growing size around the start, every 16 blocks, at a few heights. */
    private static @Nullable BlockPos cave(BlockPos from, Predicate<BlockPos> test) {
        for (int ring = 0; ring <= 400; ring++) {
            for (int dx = -ring; dx <= ring; dx++) {
                for (int dz = -ring; dz <= ring; dz += Math.abs(dx) == ring ? 1 : Math.max(1, ring * 2)) {
                    for (int y = 12; y <= 44; y += 8) {
                        BlockPos pos = new BlockPos(from.getX() + dx * 16, y, from.getZ() + dz * 16);
                        if (test.test(pos)) {
                            return pos;
                        }
                    }
                }
            }
        }
        return null;
    }
}
