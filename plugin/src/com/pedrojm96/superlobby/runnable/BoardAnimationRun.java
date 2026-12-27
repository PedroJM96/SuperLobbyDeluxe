package com.pedrojm96.superlobby.runnable;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import com.pedrojm96.core.scoreboard.CoreBoard;
import com.pedrojm96.superlobby.SuperLobby;

public class BoardAnimationRun extends BukkitRunnable {

	public SuperLobby plugin;

	public BoardAnimationRun(SuperLobby plugin) {
		this.plugin = plugin;
	}

	public void run() {
		Iterator<Map.Entry<UUID, CoreBoard>> it = plugin.playerBoards.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, CoreBoard> entry = it.next();
			Player onlinePlayer = Bukkit.getPlayer(entry.getKey());
			CoreBoard board = entry.getValue();
			if (onlinePlayer != null && onlinePlayer.isOnline() && board != null && !board.isDestroyed()) {
				board.update();
			} else {
				it.remove();
			}
		}
	}
}
