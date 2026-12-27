package com.pedrojm96.superlobby.listener;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Effect;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreVariables;
import com.pedrojm96.core.command.CoreExecuteComands;
import com.pedrojm96.core.effect.CoreFirework;
import com.pedrojm96.core.effect.CorePotionCompat;
import com.pedrojm96.core.effect.CoreSoundCompat;
import com.pedrojm96.core.effect.CoreWrittenBooks;
import com.pedrojm96.superlobby.AllString;
import com.pedrojm96.superlobby.SuperLobby;

/**
 * Handles first-join detection and welcome rewards/effects.
 */
public class FirstJoinListener implements Listener {

	private final SuperLobby plugin;

	public FirstJoinListener(SuperLobby plugin) {
		this.plugin = plugin;
	}

	@SuppressWarnings("deprecation")
	@EventHandler(priority = EventPriority.HIGHEST)
	public void firstJoinDetection(PlayerJoinEvent e) {
		final Player player = e.getPlayer();
		boolean existingPlayer = player.hasPlayedBefore();
		if (existingPlayer) {
			return;
		}

		if (plugin.configFirstJoin.getBoolean("broadcast.enabled")) {
			e.setJoinMessage(null);
			for (Player onlinePlayer : plugin.getInstance().getServer().getOnlinePlayers()) {
				for (String line : plugin.configFirstJoin.getStringList("broadcast.messages")) {
					CoreColor.message(onlinePlayer, CoreVariables.replace(line, player));
				}
			}
		}

		if (plugin.configFirstJoin.getBoolean("tell.enabled")) {
			for (String line : plugin.configFirstJoin.getStringList("tell.messages")) {
				CoreColor.message(player, CoreVariables.replace(line, player));
			}
		}

		if (plugin.configFirstJoin.getBoolean("play-sound.enabled")) {
			String soundName = plugin.configFirstJoin.getString("play-sound.sound");
			Sound sound = CoreSoundCompat.resolve(soundName);
			if (sound != null) {
				for (Player onlinePlayer : plugin.getInstance().getServer().getOnlinePlayers()) {
					onlinePlayer.playSound(onlinePlayer.getLocation(), sound, 1.0F, 1.0F);
				}
			} else if (soundName != null && !soundName.isEmpty()) {
				plugin.log.error("FirstJoin: Invalid sound '" + soundName + "'.");
			}
		}

		if (plugin.configFirstJoin.getBoolean("smoke-effect.enabled")) {
			World world = e.getPlayer().getLocation().getWorld();
			if (world != null) {
				for (int i = 0; i <= 25; i++) {
					world.playEffect(e.getPlayer().getLocation(), Effect.SMOKE, i);
				}
			}
		}

		if (plugin.configFirstJoin.getBoolean("firework.enabled")) {
			for (int i = 0; i < 5; i++) {
				int m = i * 10;
				this.plugin.getInstance().getServer().getScheduler()
						.scheduleSyncDelayedTask(this.plugin.getInstance(), new Runnable() {
							public void run() {
								if (!player.isOnline()) {
									return;
								}
								CoreFirework.spawnRandom(player.getLocation());
							}
						}, m);
			}
		}

		if (plugin.configFirstJoin.getBoolean("kit.enabled")) {
			for (ItemStack item : plugin.getItemManager().getFirstJoinKit()) {
				player.getInventory().addItem(item);
			}
		}

		if (plugin.configFirstJoin.getBoolean("written-books.enabled")) {
			CoreWrittenBooks.sendBook(player, plugin.configFirstJoin.getStringList("written-books.pages"),
					plugin.configFirstJoin.getString("written-books.title"),
					plugin.configFirstJoin.getString("written-books.name"),
					plugin.configFirstJoin.getBoolean("written-books.give-item"));
		}

		if (plugin.configFirstJoin.getBoolean("potion-effects.enabled")) {
			List<PotionEffect> effects = new ArrayList<PotionEffect>();
			for (String s : plugin.configFirstJoin.getStringList("potion-effects.effects")) {
				if (s == null || s.trim().isEmpty()) {
					continue;
				}
				String[] effect = s.split(":");
				if (effect.length < 3) {
					plugin.log.error("FirstJoin: Invalid potion effect entry '" + s + "'. Expected EFFECT:LEVEL:SECONDS.");
					continue;
				}
				PotionEffectType type = CorePotionCompat.resolve(effect[0]);
				if (type == null) {
					plugin.log.error("FirstJoin: Invalid potion effect type '" + effect[0].trim() + "'.");
					continue;
				}
				try {
					int amplifier = Integer.parseInt(effect[1].trim()) - 1;
					int duration = Integer.parseInt(effect[2].trim()) * 20;
					effects.add(new PotionEffect(type, duration, Math.max(0, amplifier)));
				} catch (NumberFormatException ex) {
					plugin.log.error("FirstJoin: Invalid numeric values in potion effect entry '" + s + "'.");
				}
			}
			if (!effects.isEmpty()) {
				player.addPotionEffects(effects);
			}
		}

		if (plugin.configFirstJoin.getBoolean("commands.enabled")) {
			for (String comando : plugin.configFirstJoin.getStringList("commands.commands")) {
				CoreExecuteComands c = new CoreExecuteComands(player, CoreVariables.replace(comando, player),
						plugin.getInstance(), AllString.prefix);
				c.execute();
			}
		}
	}
}
