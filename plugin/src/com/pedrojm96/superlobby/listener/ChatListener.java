package com.pedrojm96.superlobby.listener;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreVariables;
import com.pedrojm96.core.CoreVault;
import com.pedrojm96.core.inventory.menu.CoreMenu;
import com.pedrojm96.superlobby.AllString;
import com.pedrojm96.superlobby.SuperLobby;

/**
 * Handles chat formatting, command blacklist checks, and internal menu-open commands.
 */
public class ChatListener implements Listener {

	private final SuperLobby plugin;

	public ChatListener(SuperLobby plugin) {
		this.plugin = plugin;
	}

	@EventHandler
	public void onCcommandBloker(PlayerCommandPreprocessEvent e) {
		if (e.isCancelled()) {
			return;
		}
		Player p = e.getPlayer();

		if (plugin.config.getBoolean("commands-blacklist.enable")) {
			String bypass = plugin.config.getString("commands-blacklist.bypass");
			if (bypass == null || bypass.isEmpty() || !p.hasPermission(bypass)) {
				if (plugin.config.getStringList("commands-blacklist.list") != null) {
					for (String commands : plugin.config.getStringList("commands-blacklist.list")) {
						if (e.getMessage().contains(" ")) {
							if (e.getMessage().split(" ")[0].equalsIgnoreCase(commands)) {
								e.setCancelled(true);
								CoreColor.message(e.getPlayer(), AllString.prefix + AllString.error_no_command);
								break;
							}
						} else {
							if (e.getMessage().equalsIgnoreCase(commands)) {
								e.setCancelled(true);
								CoreColor.message(e.getPlayer(), AllString.prefix + AllString.error_no_command);
								break;
							}
						}
					}
				}
			}
		}
	}

	@EventHandler
	public void onChat(AsyncPlayerChatEvent e) {
		if (plugin.configChat.getBoolean("chat-format.enable")) {
			Player player = e.getPlayer();
			if (!player.hasPermission("superLobby.chat.magic")) {
				if (e.getMessage().contains("&k") || e.getMessage().contains("§k")) {
					e.setMessage(e.getMessage().replace("&k", "").replace("§k", ""));
				}
			}
			if (player.hasPermission("superLobby.chat.color")) {
				e.setMessage(CoreColor.colorCodes(e.getMessage()));
			}
			String format = "";

			if (CoreVault.hasPermissions()) {
				String g = CoreVault.getPrimaryGroup(player);

				if (g == null) {
					plugin.log.alert("PrimaryGroup returned null for " + player.getName() + ", using default chat format.");
					format = plugin.configChat.getString("chat-format.format.default");
				} else {
					String nonColoredg = CoreColor.clearColor(g);

					if (plugin.configChat.isSet("chat-format.format." + nonColoredg.toLowerCase())) {
						format = plugin.configChat.getString("chat-format.format." + nonColoredg.toLowerCase());
					} else {
						plugin.log.alert("The " + nonColoredg.toLowerCase() + " group was not found in the configuration.");
						ConfigurationSection formatSection = plugin.configChat.getConfigurationSection("chat-format.format");
						if (formatSection != null) {
							for (String dd : formatSection.getKeys(false)) {
								if (!nonColoredg.equals(dd)) {
									plugin.log.debug("El grupo '" + nonColoredg.toLowerCase()
											+ "' obtenido del permiso del usuario no es igual al grupo de la configuracion '"
											+ dd + "'");
								} else {
									plugin.log.debug("El grupo '" + nonColoredg.toLowerCase()
											+ "' obtenido del permiso del usuario es igual al grupo de la configuracion '"
											+ dd + "'");
								}
							}
						}
						format = plugin.configChat.getString("chat-format.format.default");
					}
					if (format != null) {
						format = format.replace("{RANK}", g);
					}
				}
			} else {
				plugin.log.alert("Permissions plugin not found, using default chat.");
				format = plugin.configChat.getString("chat-format.format.default");
			}

			if (format == null) {
				format = "{DISPLAY_NAME}: {MESSAGE}";
			}

			format = format.replace("{PLAYER_NAME}", player.getName());
			format = format.replace("{WORLD}", player.getWorld().getName());
			if (CoreVault.hasChat()) {
				String prefix = CoreVault.getPrefix(player);
				String suffix = CoreVault.getSuffix(player);
				format = format.replace("{PREFIX}", prefix != null ? prefix : "");
				format = format.replace("{SUFFIX}", suffix != null ? suffix : "");
			}
			format = CoreVariables.replace(format, player);
			format = format.replace("%", "%%");
			format = format.replace("{DISPLAY_NAME}", "%1$s");
			format = format.replace("{MESSAGE}", "%2$s");
			e.setFormat(format);
		}
	}

	@EventHandler(priority = EventPriority.HIGH)
	public void onOpenMenu(PlayerCommandPreprocessEvent e) {
		if (e.isCancelled()) {
			return;
		}
		if (!plugin.config.getBoolean("menu")) {
			return;
		}

		Player p = e.getPlayer();
		if (!e.getMessage().startsWith("/slmenuopen#")) {
			return;
		}

		String[] parts = e.getMessage().split("#", 2);
		if (parts.length < 2 || parts[1].trim().isEmpty()) {
			return;
		}
		String menuname = parts[1].trim();
		if (plugin.menus.containsKey(menuname)) {
			e.setCancelled(true);
			CoreMenu m = plugin.menus.get(menuname);
			if (m.getWorlds() != null) {
				boolean isworld = false;
				for (String world : m.getWorlds()) {
					if (world.equalsIgnoreCase(p.getWorld().getName())) {
						isworld = true;
						break;
					}
				}
				if (!isworld) {
					CoreColor.message(e.getPlayer(), AllString.prefix + AllString.error_no_world);
					return;
				}
			}

			if (m.getPerm() == null || m.getPerm().isEmpty()) {
				if (m.getSound() != null) {
					p.playSound(p.getLocation(), m.getSound(), 1.0F, 1.0F);
				}
				m.open(p);
				return;
			}

			if (!p.hasPermission(m.getPerm())) {
				CoreColor.message(e.getPlayer(), AllString.prefix + AllString.error_no_permission);
				return;
			}
			if (m.getSound() != null) {
				p.playSound(p.getLocation(), m.getSound(), 1.0F, 1.0F);
			}
			m.open(p);
		} else {
			CoreColor.message(e.getPlayer(), AllString.prefix + "Menu not found. Please inform the staff.");
		}
	}
}
