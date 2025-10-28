package com.worldswitcher;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

import java.util.HashMap;
import java.util.Map;

public class WorldSwitcherManager {

    // Guarda la última posición de cada jugador en cada mundo
    private static final Map<String, PlayerWorldData> playerDataMap = new HashMap<>();


    public static void switchWorld(ServerPlayerEntity player, Identifier worldId) {
        MinecraftServer server = player.getServer();
        RegistryKey<World> key = RegistryKey.of(RegistryKeys.WORLD, worldId);

        ServerWorld targetWorld = server.getWorld(key);

        if (targetWorld == null) {
            player.sendMessage(Text.of("§cMundo no encontrado!"), false);
            return;
        }

        // Guardar la posición actual
        playerDataMap.put(player.getUuidAsString(), 
            new PlayerWorldData(
                player.getWorld().getRegistryKey(), 
                player.getPos(),
                player.getInventory()
            )
        );
        
        player.getInventory().clear(); 


         // Teletransportar al spawn del mundo de supervivencia
        player.teleport(targetWorld, targetWorld.getSpawnPos().getX(), targetWorld.getSpawnPos().getY(), targetWorld.getSpawnPos().getZ(), player.getYaw(), player.getPitch());

        if(worldId.equals(Identifier.of("worldswitcher","creative"))){
            player.changeGameMode(GameMode.CREATIVE);
            player.sendMessage(Text.of("§aTeletransportado al mundo de creativo!"), false);
        }else if(worldId.equals(Identifier.of("worldswitcher","survival"))){
            player.changeGameMode(GameMode.SURVIVAL);
            player.sendMessage(Text.of("§aTeletransportado al mundo de supervivencia!"), false);
        }
    }

     public static void switchBack(ServerPlayerEntity player) {
        PlayerWorldData data = playerDataMap.get(player.getUuidAsString());
        if (data != null) {
            ServerWorld targetWorld = player.getServer().getWorld(data.getWorldKey());
            if (targetWorld != null) {
                // Limpiar el inventario actual
                player.getInventory().clear();
                
                // Restaurar el inventario guardado
                data.restoreInventory(player.getInventory());
                
                // Teletransportar de vuelta
                player.teleport(
                    targetWorld,
                    data.getPosition().x,
                    data.getPosition().y,
                    data.getPosition().z,
                    player.getYaw(),
                    player.getPitch()
                );
                
                player.sendMessage(Text.of("§a¡Has vuelto a tu mundo anterior!"), false);
            } else {
                player.sendMessage(Text.of("§cNo se pudo encontrar el mundo anterior"), false);
            }
        } else {
            player.sendMessage(Text.of("§cNo hay datos de mundo anterior guardados"), false);
        }

        ServerWorld originalWorld = player.getServer().getWorld(data.worldKey);
        if (originalWorld == null) {
            player.sendMessage(Text.of("§cError al cargar el mundo original!"), false);
            return;
        }

        // Teletransportar a la posición guardada
        Vec3d pos = data.position;
        player.teleport(originalWorld, pos.x, pos.y, pos.z, player.getYaw(), player.getPitch());
        player.sendMessage(Text.of("§aDe vuelta al mundo original!"), false);
    }

    public static class PlayerWorldData {
        private final RegistryKey<World> worldKey;
        private final Vec3d position;
        private final ItemStack[] inventory;
        private final ItemStack[] armor;
        private final ItemStack offHand;

        public PlayerWorldData(RegistryKey<World> worldKey, Vec3d position, PlayerInventory inventory) {
            this.worldKey = worldKey;
            this.position = position;
            
            // Guardar el inventario principal
            this.inventory = new ItemStack[inventory.main.size()];
            for (int i = 0; i < inventory.main.size(); i++) {
                this.inventory[i] = inventory.main.get(i).copy();
            }
            
            // Guardar la armadura
            this.armor = new ItemStack[inventory.armor.size()];
            for (int i = 0; i < inventory.armor.size(); i++) {
                this.armor[i] = inventory.armor.get(i).copy();
            }
            
            // Guardar la mano secundaria
            this.offHand = inventory.offHand.get(0).copy();
        }

        public RegistryKey<World> getWorldKey() {
            return worldKey;
        }

        public Vec3d getPosition() {
            return position;
        }

        public void restoreInventory(PlayerInventory inventory) {
            // Restaurar inventario principal
            for (int i = 0; i < this.inventory.length; i++) {
                inventory.main.set(i, this.inventory[i].copy());
            }
            
            // Restaurar armadura
            for (int i = 0; i < this.armor.length; i++) {
                inventory.armor.set(i, this.armor[i].copy());
            }
            
            // Restaurar mano secundaria
            inventory.offHand.set(0, this.offHand.copy());
        }
}
}