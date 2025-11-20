package org.doraji.voiceChatOcclusion;

import de.maxhenkel.voicechat.api.BukkitVoicechatService;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.EntitySoundPacketEvent;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.command.CommandExecutor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import org.bukkit.util.RayTraceResult;

import java.util.Objects;

public final class VoiceChatOcclusion extends JavaPlugin implements VoicechatPlugin, CommandExecutor {

    private static final String PLUGIN_ID = "VoiceChatOcclusion";

    @Override
    public String getPluginId() {
        return PLUGIN_ID;
    }

    @Override
    public void onEnable() {
        BukkitVoicechatService service = getServer().getServicesManager().load(BukkitVoicechatService.class);
        if (service != null) {
            service.registerPlugin(this);
            getLogger().info("VoiceChatOcclusion 플러그인이 활성화되었습니다.");
        } else {
            getLogger().warning("Simple Voice Chat 플러그인이 발견되지 않아 플러그인이 비활성화 되었습니다.");
        }
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(EntitySoundPacketEvent.class, this::onMicrophonePacket);
    }

    private void onMicrophonePacket(EntitySoundPacketEvent event) {
        VoicechatConnection senderConnection = event.getSenderConnection();
        VoicechatConnection receiverConnection = event.getReceiverConnection();

        if (senderConnection == null || receiverConnection == null) {
            return;
        }

        Player sender = Bukkit.getPlayer(senderConnection.getPlayer().getUuid());
        Player receiver = Bukkit.getPlayer(receiverConnection.getPlayer().getUuid());

        if (Objects.requireNonNull(receiver).getGameMode() == GameMode.SPECTATOR) {
            return;
        }

        if (!Objects.requireNonNull(sender).isOnline() || !receiver.isOnline()) {
            return;
        }

        if (!hasClearLineOfSight(receiver, sender)) {
            event.cancel();
        }
    }

    private boolean hasClearLineOfSight(Player viewer, Player target) {
        if (!viewer.getWorld().equals(target.getWorld())) {
            return false;
        }

        Location viewerEyeLoc = viewer.getEyeLocation();
        Location targetEyeLoc = target.getEyeLocation();
        World world = viewer.getWorld();

        if (viewerEyeLoc.distanceSquared(targetEyeLoc) < 1.5) {
            return true;
        }

        Location currentStart = viewerEyeLoc;

        while (true) {
            double distance = currentStart.distance(targetEyeLoc);
            if (distance < 0.1) {
                return true;
            }

            Vector direction = targetEyeLoc.toVector().subtract(currentStart.toVector());
            RayTraceResult result = world.rayTraceBlocks(currentStart, direction, distance, FluidCollisionMode.NEVER, true);

            if (result == null) {
                return true;
            }

            Block hitBlock = result.getHitBlock();
            if (hitBlock == null) {
                return true;
            }

            if (isSeeThroughBlock(hitBlock)) {
                currentStart = result.getHitPosition().toLocation(world).add(direction.clone().normalize().multiply(0.01));
            } else {
                return false;
            }
        }
    }

    private boolean isSeeThroughBlock(Block block) {
        Material type = block.getType();
        String typeName = type.name();

        if (typeName.endsWith("_FENCE")) return true;
        if (typeName.endsWith("_LEAVES")) return true;
        if (typeName.endsWith("_FENCE_GATE")) return true;
        if (typeName.endsWith("_WALL")) return true;
        if (typeName.endsWith("_DOOR")) return true;
        if (typeName.endsWith("_SLAB")) return true;
        if (typeName.endsWith("_STAIRS")) return true;
        if (typeName.endsWith("_TRAPDOOR")) return true;
        if (typeName.endsWith("_POT")) return true;
        if (typeName.endsWith("_BED")) return true;
        if (typeName.endsWith("_CANDLE")) return true;
        if (typeName.endsWith("_GRATE")) return true;
        if (typeName.endsWith("_HEAD")) return true;
        if (typeName.endsWith("_SKULL")) return true;
        if (typeName.endsWith("_SIGN")) return true;
        if (typeName.endsWith("_CAMPFIRE")) return true;
        if (typeName.endsWith("ANVIL")) return true;
        if (typeName.endsWith("LANTERN")) return true;

        if (type == Material.IRON_BARS) return true;
        if (type == Material.CAULDRON) return true;
        if (type == Material.COBWEB) return true;
        if (type == Material.LECTERN) return true;
        if (type == Material.HOPPER) return true;
        if (type == Material.SPAWNER) return true;
        if (type == Material.BAMBOO) return true;
        if (type == Material.TURTLE_EGG) return true;
        if (type == Material.MANGROVE_ROOTS) return true;
        if (type == Material.CHORUS_PLANT) return true;
        if (type == Material.BELL) return true;
        if (type == Material.HEAVY_CORE) return true;
        if (type == Material.BREWING_STAND) return true;
        if (type == Material.SLIME_BLOCK) return true;
        if (type == Material.HONEY_BLOCK) return true;
        if (type == Material.SCAFFOLDING) return true;
        if (type == Material.LIGHTNING_ROD) return true;
        if (type == Material.BARRIER) return true;
        if (type == Material.CONDUIT) return true;
        if (type == Material.PISTON_HEAD) return true;
        if (type == Material.END_ROD) return true;
        return typeName.endsWith("_GLASS_PANE");
    }
}