package xyz.jpenilla.squaremap.paper.command;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.audience.ForwardingAudience;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.command.CommandSender;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import xyz.jpenilla.squaremap.common.command.Commander;
import xyz.jpenilla.squaremap.common.command.PlayerCommander;
import xyz.jpenilla.squaremap.paper.util.CraftBukkitHelper;

// 26.4 port: wraps a Bukkit CommandSender (legacy Cloud command manager) instead of a Brigadier CommandSourceStack.
@DefaultQualifier(NonNull.class)
public class PaperCommander implements Commander, ForwardingAudience.Single {
    private final CommandSender sender;

    private PaperCommander(final CommandSender sender) {
        this.sender = sender;
    }

    @Override
    public Audience audience() {
        return this.sender;
    }

    @Override
    public boolean hasPermission(final String permission) {
        return this.sender.hasPermission(permission);
    }

    public CommandSender sender() {
        return this.sender;
    }

    @Override
    public Object commanderId() {
        return this.sender;
    }

    public static PaperCommander from(final CommandSender sender) {
        if (sender instanceof org.bukkit.entity.Player) {
            return new Player(sender);
        }
        return new PaperCommander(sender);
    }

    public static final class Player extends PaperCommander implements PlayerCommander {
        private Player(final CommandSender sender) {
            super(sender);
        }

        public org.bukkit.entity.Player bukkit() {
            return (org.bukkit.entity.Player) this.sender();
        }

        @Override
        public ServerPlayer player() {
            return CraftBukkitHelper.serverPlayer(this.bukkit());
        }

        @Override
        public Object commanderId() {
            return this.bukkit().getUniqueId();
        }
    }
}
