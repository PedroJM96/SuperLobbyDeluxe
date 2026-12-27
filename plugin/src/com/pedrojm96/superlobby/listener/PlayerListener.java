package com.pedrojm96.superlobby.listener;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreEventCompat;
import com.pedrojm96.core.CoreSpigotUpdater;
import com.pedrojm96.core.CoreUtils;
import com.pedrojm96.core.CoreVariables;
import com.pedrojm96.core.CoreViaVersion;
import com.pedrojm96.core.effect.CoreActionBar;
import com.pedrojm96.core.effect.CoreBossBar;
import com.pedrojm96.core.effect.CorePlayerListHeaderFooter;
import com.pedrojm96.core.effect.CoreTitles;
import com.pedrojm96.core.inventory.CoreItem;
import com.pedrojm96.superlobby.AllString;
import com.pedrojm96.superlobby.CustomEvents;
import com.pedrojm96.superlobby.SuperLobby;

/**
 * Handles player join/quit lifecycle, lobby items, movement features (void-tp, jump-pads),
 * custom events, scoreboard lifecycle, and async op update notifications.
 */
public class PlayerListener implements Listener {

	public SuperLobby plugin;

	public PlayerListener(SuperLobby plugin) {
		this.plugin = plugin;
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void onJoinClear(PlayerJoinEvent e) {
		if (plugin.config.getBoolean("join-clear-inventory")) {
			if (plugin.config.getBoolean("join-clear-inventory-bypass")) {
				if (!e.getPlayer().hasPermission("join.bypass.clearinventory")) {
					e.getPlayer().getInventory().clear();
				}
			} else {
				e.getPlayer().getInventory().clear();
			}
		}
		if (plugin.config.getBoolean("join-clear-chat")) {
			if (plugin.config.getBoolean("join-clear-chat-bypass")) {
				if (!e.getPlayer().hasPermission("join.bypass.clearchat")) {
					for (int i = 0; i < 120; i++) {
						e.getPlayer().sendMessage("");
					}
				}
			} else {
				for (int i = 0; i < 120; i++) {
					e.getPlayer().sendMessage("");
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void onJoinSpawn(PlayerJoinEvent e) {
		if (plugin.config.getBoolean("join-spawn")) {
			plugin.teleportToSpawn(e.getPlayer());
		}
	}

	@EventHandler(priority = EventPriority.HIGH)
	public void onJoinLobbyItem(PlayerJoinEvent e) {
		if (plugin.config.getBoolean("lobby-items.enable") && plugin.config.getBoolean("lobby-items.join-server")) {
			if (plugin.isWorldRadius(e.getPlayer().getLocation(), "lobby-items")) {
				plugin.getItemManager().giveLobbyItems(e.getPlayer());
			}
		}
	}

	@EventHandler
	public void onRespawnLobbyItem(final PlayerRespawnEvent e) {
		if (plugin.config.getBoolean("lobby-items.respawn")) {
			final UUID playerId = e.getPlayer().getUniqueId();
			Bukkit.getScheduler().scheduleSyncDelayedTask(plugin.getInstance(), new Runnable() {
				public void run() {
					Player player = Bukkit.getPlayer(playerId);
					if (player == null || !player.isOnline()) {
						return;
					}
					if (plugin.isWorldRadius(player.getLocation(), "lobby-items")) {
						plugin.getItemManager().giveLobbyItems(player);
					}
				}
			}, 2L);
		}
	}

	@EventHandler
	public void changeWorldLobbyItem(final PlayerChangedWorldEvent e) {
		if (plugin.config.getBoolean("lobby-items.join-world")) {
			final UUID playerId = e.getPlayer().getUniqueId();
			Bukkit.getScheduler().scheduleSyncDelayedTask(plugin.getInstance(), new Runnable() {
				public void run() {
					Player player = Bukkit.getPlayer(playerId);
					if (player == null || !player.isOnline()) {
						return;
					}
					if (plugin.isWorldRadius(player.getLocation(), "lobby-items")) {
						plugin.getItemManager().giveLobbyItems(player);
					}
				}
			}, 2L);
		}
	}

	@EventHandler
	public void onLobbyItemClick(PlayerInteractEvent e) {
		if (CoreEventCompat.isOffHand(e)) {
			return;
		}
		if (plugin.config.getBoolean("lobby-items.enable")) {
			if (plugin.isWorldRadius(e.getPlayer().getLocation(), "lobby-items")) {
				if ((e.getAction() == Action.RIGHT_CLICK_AIR) || (e.getAction() == Action.RIGHT_CLICK_BLOCK)) {
					ItemStack itemInHand = e.getItem();
					for (CoreItem item : plugin.getItemManager().getItems()) {
						if (item.like(itemInHand, e.getPlayer())) {
							e.setCancelled(true);
							if (item.getVersionCheck() && (CoreViaVersion.getApi() != null)) {
								int playerversion = CoreViaVersion.getPlayerClientVersion(e.getPlayer());
								boolean vali = false;
								for (String realversion : item.getVersionList()) {
									int protocolversion = CoreViaVersion.getProtocolVersion(realversion);
									if (protocolversion == playerversion) {
										vali = true;
										break;
									}
								}
								if (vali) {
									if (item.hasPerm(e.getPlayer())) {
										item.executeCommands(e.getPlayer(), plugin.loader,
												AllString.prefix + AllString.click_wait, AllString.prefix);
										e.getPlayer().updateInventory();
									} else {
										e.getPlayer().sendMessage(
												CoreColor.colorCodes(AllString.prefix + AllString.error_no_permission));
									}
								} else {
									CoreColor.message(e.getPlayer(), AllString.prefix + item.getNoVersionMessage());
								}
							} else {
								if (item.hasPerm(e.getPlayer())) {
									item.executeCommands(e.getPlayer(), plugin.loader,
											AllString.prefix + AllString.click_wait, AllString.prefix);
									e.getPlayer().updateInventory();
								} else {
									e.getPlayer().sendMessage(
											CoreColor.colorCodes(AllString.prefix + AllString.error_no_permission));
								}
							}
							break;
						}
					}
				}
			}
		}
	}

	@EventHandler
	public void onVoidTP(PlayerMoveEvent e) {
		if (e.getTo() == null
				|| (e.getFrom().getBlockX() == e.getTo().getBlockX()
						&& e.getFrom().getBlockY() == e.getTo().getBlockY()
						&& e.getFrom().getBlockZ() == e.getTo().getBlockZ())) {
			return;
		}
		if (plugin.config.getBoolean("void-tp.enable")) {
			if (plugin.isWorldRadius(e.getPlayer().getLocation(), "void-tp")) {
				if (e.getPlayer().getLocation().getY() < plugin.config.getInt("void-tp.level")) {
					Set<String> k = plugin.configSpawn.getKeys(false);
					if (k == null || k.isEmpty()) {
						if (e.getPlayer().getWorld().getSpawnLocation() == null) {
							return;
						}
						e.getPlayer().teleport(e.getPlayer().getWorld().getSpawnLocation());
						plugin.log.debug(
								"Void-TP: The spawn has not been established, trying to send to the spawn by defeto of the world.");
					} else {
						plugin.teleportToSpawn(e.getPlayer());
					}
				}
			}
		}
	}

	@EventHandler
	public void onJumpPlate(PlayerMoveEvent e) {
		if (e.getTo() == null
				|| (e.getFrom().getBlockX() == e.getTo().getBlockX()
						&& e.getFrom().getBlockY() == e.getTo().getBlockY()
						&& e.getFrom().getBlockZ() == e.getTo().getBlockZ())) {
			return;
		}
		if (plugin.config.getBoolean("jump-pads.enable")) {
			if (plugin.isWorldRadius(e.getTo(), "jump-pads")) {
				Material mat1 = plugin.jumpPadMaterial;
				if (mat1 == null) {
					return;
				}
				if (e.getTo().getBlock().getType() == mat1) {
					Vector vector = e.getPlayer().getLocation().getDirection().multiply(1.5D).setY(1.0D);
					e.getPlayer().setVelocity(vector);
					e.getPlayer().setFallDistance(-9999.0F);
					Sound sound = plugin.jumpPadSound;
					if (sound != null) {
						e.getPlayer().playSound(e.getTo(), sound, 1.0F, 1.0F);
					}
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGH)
	public void onJoinEffets(PlayerJoinEvent e) {
		if (plugin.config.getBoolean("join-boss-bar.enable")) {
			String mesage = CoreVariables.replace(plugin.config.getString("join-boss-bar.message"), e.getPlayer());
			String bc = plugin.config.getString("join-boss-bar.color");
			String bs = plugin.config.getString("join-boss-bar.style");
			int time = plugin.config.getInt("join-boss-bar.seconds");
			CoreBossBar.sendBossBar(e.getPlayer(), mesage, bc, bs, time < 1 ? 1 : time, plugin.getInstance());
		}

		if (plugin.config.getBoolean("join-tab.enable")) {
			String h = CoreVariables.replace(plugin.config.getString("join-tab.header"), e.getPlayer());
			String f = CoreVariables.replace(plugin.config.getString("join-tab.footer"), e.getPlayer());
			CorePlayerListHeaderFooter.sendHeaderFooter(e.getPlayer(), h, f);
		}

		if (plugin.config.getBoolean("join-titles.enable")) {
			int fadeIn = plugin.config.getInt("join-titles.fade-in");
			int stay = plugin.config.getInt("join-titles.stay");
			int fadeOut = plugin.config.getInt("join-titles.fade-out");
			String t = CoreVariables.replace(plugin.config.getString("join-titles.title"), e.getPlayer());
			String st = CoreVariables.replace(plugin.config.getString("join-titles.sub-title"), e.getPlayer());
			CoreTitles.sendTitles(e.getPlayer(), fadeIn, stay, fadeOut, t, st);
		}

		if (plugin.config.getBoolean("join-motd.enable")) {
			List<String> motd = CoreVariables.replaceList(plugin.config.getStringList("join-motd.message"),
					e.getPlayer());
			for (String line : motd) {
				e.getPlayer().sendMessage(line);
			}
		}

		if (plugin.config.getBoolean("join-action-bar.enable")) {
			String msg = CoreVariables.replace(plugin.config.getString("join-action-bar.message"), e.getPlayer());
			int time = plugin.config.getInt("join-action-bar.seconds");
			CoreActionBar.sendActionBar(e.getPlayer(), msg, time * 20, plugin.getInstance());
		}
	}

	@EventHandler(priority = EventPriority.HIGH)
	public void onCustomJoin(PlayerJoinEvent e) {
		if (plugin.config.getBoolean("custom-events")) {
			for (CustomEvents cj : plugin.customEvents) {
				if (e.getPlayer().hasPermission(cj.getPermission())) {
					if (cj.hasJoinMessage()) {
						if (cj.getJoinMessage().equalsIgnoreCase("none")) {
							e.setJoinMessage(null);
						} else {
							e.setJoinMessage(CoreVariables.replace(cj.getJoinMessage(), e.getPlayer()));
						}
					}
					if (cj.hasJoinFirework()) {
						cj.sendJoinFirework(e.getPlayer());
					}
					if (cj.hasJoinSound()) {
						cj.sendJoinSound(e.getPlayer());
					}
					if (cj.hasJoinGamemode()) {
						cj.sendJoinGamemode(e.getPlayer());
					}
					if (cj.hasJoinComands()) {
						cj.sendJoinComands(e.getPlayer());
					}
					break;
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGH)
	public void onCustomQuit(PlayerQuitEvent e) {
		if (plugin.config.getBoolean("custom-events")) {
			for (CustomEvents cj : plugin.customEvents) {
				if (e.getPlayer().hasPermission(cj.getPermission())) {
					if (cj.hasQuitMessage()) {
						if (cj.getQuitMessage().equalsIgnoreCase("none")) {
							e.setQuitMessage(null);
						} else {
							e.setQuitMessage(CoreVariables.replace(cj.getQuitMessage(), e.getPlayer()));
						}
					}
					break;
				}
			}
		}
	}

	@EventHandler
	public void onLeaveCache(PlayerQuitEvent e) {
		plugin.getItemManager().clearCooldown(e.getPlayer().getName());
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onJoinBoard(final PlayerJoinEvent e) {
		plugin.getBoardManager().applyBoard(e.getPlayer());
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void onQuitBoard(PlayerQuitEvent e) {
		plugin.getBoardManager().clearBoard(e.getPlayer());
	}

	@EventHandler
	public void onChangeWorldBoard(PlayerChangedWorldEvent e) {
		if (plugin.configBoard.getBoolean("settings-enable")) {
			final UUID playerId = e.getPlayer().getUniqueId();
			Bukkit.getScheduler().scheduleSyncDelayedTask(plugin.getInstance(), new Runnable() {
				public void run() {
					Player p = Bukkit.getPlayer(playerId);
					if (p == null || !p.isOnline()) {
						plugin.getBoardManager().removeBoard(playerId);
						return;
					}
					plugin.getBoardManager().applyBoard(p);
				}
			}, 2L);
		}
	}

	@EventHandler
	public void PlayerJoinUpdateCheck(PlayerJoinEvent e) {
		if (plugin.config.getBoolean("update-check")) {
			final UUID playerId = e.getPlayer().getUniqueId();
			if (e.getPlayer().isOp()) {
				new BukkitRunnable() {
					public void run() {
						CoreSpigotUpdater updater = new CoreSpigotUpdater(plugin.getInstance(), 20400);
						try {
							if (updater.checkForUpdates()) {
								final String url = updater.getResourceURL();
								CoreUtils.runSync(plugin.getInstance(), new Runnable() {
									public void run() {
										Player p = Bukkit.getPlayer(playerId);
										if (p != null && p.isOnline()) {
											CoreColor.message(p, AllString.prefix
													+ "&7Update avaliable for SuperLobby. Please update to recieve latest version.");
											CoreColor.message(p, AllString.prefix + "&7" + url);
										}
									}
								});
							}
						} catch (Exception ignored) {
						}
					}
				}.runTaskAsynchronously(plugin.getInstance());
			}
		}
	}
}
