package com.pedrojm96.superlobby.manager;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreUtils;
import com.pedrojm96.superlobby.AllString;
import com.pedrojm96.superlobby.Spawn;
import com.pedrojm96.superlobby.Spawns;
import com.pedrojm96.superlobby.SuperLobby;

/**
 * Manages lobby spawns, teleportation, and world/spawn-radius protection checks.
 */
public class SpawnManager {

	private final SuperLobby plugin;
	private Map<String, Spawns> spawnss = new HashMap<String, Spawns>();

	public SpawnManager(SuperLobby plugin) {
		this.plugin = plugin;
	}

	public Map<String, Spawns> getSpawnsMap() {
		return this.spawnss;
	}

	public void load() {
		this.spawnss = new HashMap<String, Spawns>();
		Set<String> k = plugin.configSpawn.getKeys(false);
		if (k != null && !k.isEmpty()) {
			for (String s : k) {
				String worldName = plugin.configSpawn.getString(s + ".world");
				World w = (worldName != null) ? plugin.getInstance().getServer().getWorld(worldName) : null;
				if (w == null) {
					plugin.log.alert("Spawn '" + s + "' could not be loaded because world '" + worldName + "' is not loaded.");
					continue;
				}
				String perm = plugin.configSpawn.contains(s + ".permission") ? plugin.configSpawn.getString(s + ".permission") : "none";
				if (perm == null || perm.isEmpty()) {
					perm = "none";
				}
				double x = plugin.configSpawn.getDouble(s + ".x");
				double y = plugin.configSpawn.getDouble(s + ".y");
				double z = plugin.configSpawn.getDouble(s + ".z");
				int yaw = plugin.configSpawn.getInt(s + ".yaw");
				int pi = plugin.configSpawn.getInt(s + ".pi");
				Spawn spawn = new Spawn(new Location(w, x, y, z, yaw, pi), s);
				if (plugin.configSpawn.contains(s + ".protection-radius")) {
					spawn.setProtection_radius(plugin.configSpawn.getInt(s + ".protection-radius"));
				}
				if (this.spawnss.containsKey(perm)) {
					this.spawnss.get(perm).add(spawn);
				} else {
					Spawns spawns = new Spawns();
					spawns.add(spawn);
					this.spawnss.put(perm, spawns);
				}
			}
		}
		plugin.spawnss = this.spawnss;
	}

	public void teleportToSpawn(final Player p) {
		if (this.spawnss.isEmpty()) {
			Bukkit.getScheduler().scheduleSyncDelayedTask(plugin.getInstance(), new Runnable() {
				public void run() {
					if (p.isOnline()) {
						CoreColor.message(p, AllString.prefix + AllString.error_spawn_not_set);
					}
				}
			}, 10);
		} else {
			boolean vipSpawn = false;
			for (String perm : this.spawnss.keySet()) {
				if (perm != null && !perm.equals("none") && p.hasPermission(perm)) {
					Location loc = this.spawnss.get(perm).nextSpawn();
					if (loc != null && loc.getWorld() != null) {
						p.teleport(loc);
						vipSpawn = true;
						break;
					}
				}
			}
			if (!vipSpawn) {
				if (this.spawnss.containsKey("none")) {
					Location loc = this.spawnss.get("none").nextSpawn();
					if (loc != null && loc.getWorld() != null) {
						p.teleport(loc);
					} else {
						CoreColor.message(p, AllString.prefix + AllString.error_spawn_not_set);
					}
				} else {
					CoreColor.message(p, AllString.prefix + AllString.error_spawn_not_set);
				}
			}
		}
	}

	public void teleportToSpawn(final Player p, String name) {
		if (this.spawnss.isEmpty()) {
			Bukkit.getScheduler().scheduleSyncDelayedTask(plugin.getInstance(), new Runnable() {
				public void run() {
					if (p.isOnline()) {
						CoreColor.message(p, AllString.prefix + AllString.error_spawn_not_set);
					}
				}
			}, 10);
		} else {
			Spawn spawn = this.getSpawn(name);
			if (spawn != null && spawn.getLocation() != null && spawn.getLocation().getWorld() != null) {
				p.teleport(spawn.getLocation());
			} else {
				CoreColor.message(p, AllString.prefix + AllString.error_spawn_not_set);
			}
		}
	}

	public Spawn getSpawn(String name) {
		for (String perm : this.spawnss.keySet()) {
			for (Spawn spawn : this.spawnss.get(perm).getSpawns()) {
				if (spawn.getName().equalsIgnoreCase(name)) {
					return spawn;
				}
			}
		}
		return null;
	}

	public boolean isWorldRadius(Location check, String path) {
		if (plugin.config.getBoolean(path + ".use-spawn-radius")) {
			return this.isInSpawnRadius(check);
		}
		if (check == null || check.getWorld() == null) {
			return false;
		}
		return plugin.config.getStringList(path + ".world").contains(check.getWorld().getName());
	}

	public boolean isInSpawnRadius(Location check) {
		for (Spawns spawns : this.spawnss.values()) {
			for (Spawn spawn : spawns.spawns) {
				if (isInRadius(check, spawn.getLocation(), spawn.getProtection_radius())) {
					return true;
				}
			}
		}
		return false;
	}

	public static boolean isInRadius(Location check, Location start, double radius) {
		return CoreUtils.isInRadius(start, check, radius);
	}
}
