package com.pedrojm96.superlobby.listener;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import com.pedrojm96.core.CoreMaterial;
import com.pedrojm96.superlobby.SuperLobby;

/**
 * Handles lobby world protections: item drop/pickup, item frames, armor stands,
 * farmland trampling, and consolidated block interaction restrictions.
 */
public class ProtectionListener implements Listener {

	private final SuperLobby plugin;

	public ProtectionListener(SuperLobby plugin) {
		this.plugin = plugin;
	}

	private boolean canBypassProtection(Player player) {
		return (player.isOp() || player.hasPermission("superlobby.staff"))
				&& player.getGameMode() == GameMode.CREATIVE;
	}

	@EventHandler
	public void onDropItem(PlayerDropItemEvent e) {
		if (e.isCancelled()) {
			return;
		}
		if (plugin.config.getBoolean("disable-drop-item.enable")
				&& plugin.isWorldRadius(e.getPlayer().getLocation(), "disable-drop-item")) {
			e.setCancelled(!canBypassProtection(e.getPlayer()));
		}
	}

	@EventHandler
	public void onPickUpItems(EntityPickupItemEvent e) {
		if (e.isCancelled() || !(e.getEntity() instanceof Player)) {
			return;
		}
		Player player = (Player) e.getEntity();
		if (plugin.config.getBoolean("disable-pick-up-items.enable")
				&& plugin.isWorldRadius(player.getLocation(), "disable-pick-up-items")) {
			e.setCancelled(!canBypassProtection(player));
		}
	}

	@EventHandler
	public void onPlayerInteractEntity(PlayerInteractEntityEvent e) {
		if (e.isCancelled()) {
			return;
		}
		if (plugin.config.getBoolean("frame-protect.enable")
				&& e.getRightClicked() instanceof ItemFrame
				&& plugin.isWorldRadius(e.getPlayer().getLocation(), "frame-protect")) {
			e.setCancelled(!canBypassProtection(e.getPlayer()));
		}
	}

	@EventHandler
	public void onArmorStandsClick(PlayerArmorStandManipulateEvent e) {
		if (e.isCancelled()) {
			return;
		}
		if (plugin.config.getBoolean("disable-armorstands-interaction.enable")
				&& plugin.isWorldRadius(e.getPlayer().getLocation(), "disable-armorstands-interaction")) {
			e.setCancelled(!canBypassProtection(e.getPlayer()));
		}
	}

	@EventHandler
	public void onSoilChangePlayer(PlayerInteractEvent e) {
		if (plugin.config.getBoolean("farm-protect.enable")
				&& e.getAction() == Action.PHYSICAL
				&& e.getClickedBlock() != null
				&& plugin.isWorldRadius(e.getPlayer().getLocation(), "farm-protect")
				&& CoreMaterial.isFarmland(e.getClickedBlock().getType())) {
			e.setCancelled(true);
		}
	}

	@EventHandler
	public void onBlockInteraction(PlayerInteractEvent e) {
		if (e.isCancelled() || e.getClickedBlock() == null) {
			return;
		}
		Action action = e.getAction();
		if (action != Action.RIGHT_CLICK_BLOCK && action != Action.LEFT_CLICK_BLOCK) {
			return;
		}
		Material type = e.getClickedBlock().getType();
		Player player = e.getPlayer();

		if (type == Material.NOTE_BLOCK) {
			if (plugin.config.getBoolean("disable-noteblock-interaction.enable")
					&& plugin.isWorldRadius(player.getLocation(), "disable-noteblock-interaction")) {
				e.setCancelled(!canBypassProtection(player));
			}
			return;
		}

		if (action != Action.RIGHT_CLICK_BLOCK) {
			return;
		}

		String configPath = null;
		if (CoreMaterial.isMaterial(type, "DISPENSER")) {
			configPath = "disable-dispenser-interaction";
		} else if (CoreMaterial.isButton(type)) {
			configPath = "disable-button-interaction";
		} else if (CoreMaterial.isTrapdoor(type)) {
			configPath = "disable-trapdoor-interaction";
		} else if (CoreMaterial.isFenceGate(type)) {
			configPath = "disable-fence-gate-interaction";
		} else if (CoreMaterial.isMaterial(type, "HOPPER", "HOPPER_MINECART")) {
			configPath = "disable-hopper-interaction";
		} else if (CoreMaterial.isMaterial(type, "DROPPER")) {
			configPath = "disable-dropper-interaction";
		} else if (CoreMaterial.isMaterial(type, "DAYLIGHT_DETECTOR",
				"DAYLIGHT_DETECTOR_INVERTED", "LEGACY_DAYLIGHT_DETECTOR_INVERTED")) {
			configPath = "disable-daylight-sensor-interaction";
		} else if (CoreMaterial.isDoor(type)) {
			configPath = "disable-door-interaction";
		}

		if (configPath != null
				&& plugin.config.getBoolean(configPath + ".enable")
				&& plugin.isWorldRadius(player.getLocation(), configPath)) {
			e.setCancelled(!canBypassProtection(player));
		}
	}
}
