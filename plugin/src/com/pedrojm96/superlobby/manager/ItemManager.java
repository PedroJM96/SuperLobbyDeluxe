package com.pedrojm96.superlobby.manager;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.pedrojm96.core.CoreMaterial;
import com.pedrojm96.core.CoreUtils;
import com.pedrojm96.core.CoreVersion;
import com.pedrojm96.core.inventory.CoreItem;
import com.pedrojm96.superlobby.SuperLobby;

/**
 * Manages lobby hotbar items and the first-join kit.
 */
public class ItemManager {

	private final SuperLobby plugin;
	private List<CoreItem> items = new ArrayList<CoreItem>();
	private List<ItemStack> firstJoinKit = new ArrayList<ItemStack>();

	public ItemManager(SuperLobby plugin) {
		this.plugin = plugin;
	}

	public List<CoreItem> getItems() {
		return this.items;
	}

	public List<ItemStack> getFirstJoinKit() {
		return this.firstJoinKit;
	}

	public void loadItems() {
		this.items = new ArrayList<CoreItem>();
		Set<String> keys = plugin.configItem.getKeys(false);
		for (String key : keys) {
			ConfigurationSection nodo = plugin.configItem.getConfigurationSection(key);
			if (nodo == null) {
				continue;
			}
			if (!nodo.isSet("name")) {
				plugin.log.error("Lobby-Item: The item " + key + " has no name!");
			} else if ((!nodo.isSet("material")) && (!nodo.isSet("material-old"))) {
				plugin.log.debug("Lobby-Item: The item " + key + " does not have a defined material value, using id instead.!");
				if (!nodo.isSet("id")) {
					plugin.log.error("Lobby-Item: The item " + key + " has no Material or ID!");
				} else if ((nodo.getInt("id") == 0) || (CoreMaterial.getMaterial(nodo.getInt("id")) == null)) {
					plugin.log.error("Lobby-Item: The item " + key + " has an invalid item ID: " + nodo.getInt("id") + ".");
				} else {
					CoreItem item = new CoreItem(CoreMaterial.getMaterial(nodo.getInt("id")));
					item.setDelay(Integer.valueOf(nodo.getInt("delay")));
					item.setPerm(nodo.getString("permission"));
					item.setName(nodo.getString("name"));
					item.setSlot(Integer.valueOf(nodo.getInt("slot")));
					item.setEnchantGlow(nodo.getBoolean("enchant-glow"));
					item.setData(Short.valueOf((short) nodo.getInt("data")));
					item.setVersionCheck(nodo.getBoolean("version-check"));
					item.setVersionList(nodo.getStringList("version-list"));
					item.setNoVersionMessage(nodo.getString("no-version-message"));
					if ((nodo.isSet("lore")) && (nodo.isList("lore"))) {
						item.setLore(nodo.getStringList("lore"));
					}
					if ((nodo.contains("skull")) && (nodo.isSet("skull"))) {
						item.setSkull(nodo.getString("skull"));
					}
					if ((nodo.isSet("commands")) && (nodo.isList("commands"))) {
						item.setCommands(nodo.getStringList("commands"));
					}
					this.items.add(item);
				}
			} else {
				String mate_data;
				if (CoreVersion.getVersion().esMenorIgual(CoreVersion.v1_12_x)) {
					if (nodo.isSet("material-old")) {
						mate_data = nodo.getString("material-old");
					} else {
						mate_data = nodo.getString("material");
					}
				} else {
					if (nodo.isSet("material")) {
						mate_data = nodo.getString("material");
					} else {
						mate_data = nodo.getString("material-old");
					}
				}

				String rawMate = (mate_data != null && mate_data.contains(":")) ? mate_data.split(":")[0].trim() : mate_data;
				Material resolvedMaterial = CoreMaterial.matchMaterial(rawMate);
				if (resolvedMaterial == null) {
					plugin.log.error("Lobby-Item: The item " + key + " has an invalid item Material: " + rawMate + ".");
				} else {
					short data;
					if (mate_data.contains(":")) {
						data = Short.valueOf(mate_data.split(":")[1].trim());
					} else {
						data = Short.valueOf((short) nodo.getInt("data"));
					}

					CoreItem item = new CoreItem(resolvedMaterial);
					item.setDelay(Integer.valueOf(nodo.getInt("delay")));
					item.setPerm(nodo.getString("permission"));
					item.setName(nodo.getString("name"));
					item.setSlot(Integer.valueOf(nodo.getInt("slot")));
					item.setEnchantGlow(nodo.getBoolean("enchant-glow"));
					item.setData(data);
					if ((nodo.isSet("lore")) && (nodo.isList("lore"))) {
						item.setLore(nodo.getStringList("lore"));
					}
					if ((nodo.contains("skull")) && (nodo.isSet("skull"))) {
						item.setSkull(nodo.getString("skull"));
					}
					if ((nodo.isSet("commands")) && (nodo.isList("commands"))) {
						item.setCommands(nodo.getStringList("commands"));
					}
					this.items.add(item);
				}
			}
		}
		plugin.items = this.items;
	}

	public void loadFirstJoinKit() {
		if (plugin.configFirstJoin.getBoolean("kit.enabled")) {
			this.firstJoinKit = new ArrayList<ItemStack>();
			for (String mate_data_amount : plugin.configFirstJoin.getStringList("kit.items")) {
				String mate_data;
				int amount = 1;
				if (mate_data_amount.contains(",")) {
					mate_data = mate_data_amount.split(",")[0];
					amount = CoreUtils.toint(mate_data_amount.split(",")[1]);
				} else {
					mate_data = mate_data_amount;
				}

				String rawMate = mate_data.contains(":") ? mate_data.split(":")[0].trim() : mate_data.trim();
				Material mat = CoreMaterial.matchMaterial(rawMate);
				if (mat == null) {
					plugin.getLog().error("FirstJoin: The item " + mate_data.trim().toUpperCase() + " has an invalid item Material.");
				} else {
					Short data = 0;
					if (mate_data.contains(":")) {
						data = Short.valueOf(mate_data.split(":")[1].trim());
					}
					ItemStack item = new ItemStack(mat, amount);
					if (data != null && data.shortValue() > 0) {
						CoreMaterial.setDamage(item, data.shortValue());
					}
					this.firstJoinKit.add(item);
				}
			}
		}
		plugin.firsjoinkit = this.firstJoinKit;
	}

	public void giveLobbyItems(Player player) {
		if (player == null || !player.isOnline()) {
			return;
		}
		for (CoreItem item : this.items) {
			if (item.hasPerm(player)) {
				item.give(player, plugin.loader);
			} else {
				plugin.log.debug("The player " + player.getName() + " do not have permission to receive the item " + item.getName());
			}
		}
	}

	public void reloadItems() {
		if (plugin.config.getBoolean("lobby-items.enable")) {
			List<String> worlds = plugin.config.getStringList("lobby-items.world");
			for (Player p : Bukkit.getOnlinePlayers()) {
				if (worlds.contains(p.getWorld().getName())) {
					giveLobbyItems(p);
				}
			}
		}
	}

	public void clearCooldown(String playerName) {
		if (playerName == null) {
			return;
		}
		for (CoreItem item : this.items) {
			if (item.getCooldown().containsKey(playerName)) {
				item.getCooldown().remove(playerName);
			}
		}
	}
}
