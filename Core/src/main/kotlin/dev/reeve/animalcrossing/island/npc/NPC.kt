package dev.reeve.animalcrossing.island.npc

import com.mojang.authlib.GameProfile
import com.mojang.authlib.properties.Property
import net.minecraft.network.protocol.game.*
import net.minecraft.server.level.ClientInformation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Pose
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.craftbukkit.v1_21_R3.CraftServer
import org.bukkit.craftbukkit.v1_21_R3.CraftWorld
import org.bukkit.craftbukkit.v1_21_R3.entity.CraftPlayer
import org.bukkit.entity.Player
import java.util.*

class NPC(val name: String, val location: Location, skin: Pair<String, String>) {
    @Transient
    val entityPlayer: ServerPlayer

    init {
        val server = ((Bukkit.getServer()) as CraftServer).server
        val world = (Bukkit.getWorld("world") as CraftWorld).handle
        val profile = GameProfile(UUID.randomUUID(), "§6$name")
        profile.properties.put("textures", Property("textures", skin.first, skin.second))

        // TODO: NMS 1.21 requires ClientInformation parameter - may need adjustment
        entityPlayer = ServerPlayer(server, world, profile, ClientInformation.createDefault())
        entityPlayer.setPos(location.x, location.y, location.z)
        entityPlayer.setRot(location.yaw, location.pitch)

        // TODO: DataWatcher API changed - verify this sets all skin layers visible
        entityPlayer.entityData.set(ServerPlayer.DATA_PLAYER_MODE_CUSTOMISATION, 0xFF.toByte())
    }

    fun sendPacket(player: Player) {
        player as CraftPlayer

        // TODO: Packet API changed in 1.21 - verify these packets work correctly
        val connection = player.handle.connection

        // Add player to tab list
        connection.send(ClientboundPlayerInfoUpdatePacket(
            ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER,
            entityPlayer
        ))

        // Spawn the NPC entity
        connection.send(ClientboundAddEntityPacket(entityPlayer))

        // Set head rotation
        connection.send(ClientboundRotateHeadPacket(
            entityPlayer,
            (entityPlayer.yRot * 256 / 360).toByte()
        ))
    }

    // TODO: NPCEntity class may need updating if used - constructor signature changed
    // Commented out for now as it appears unused
    /*
    class NPCEntity(
        minecraftServer: MinecraftServer?,
        worldServer: ServerLevel?,
        gameProfile: GameProfile?,
        clientInformation: ClientInformation?
    ) : ServerPlayer(minecraftServer, worldServer, gameProfile, clientInformation) {
        init {

        }
    }
    */
}