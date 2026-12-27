package com.pedrojm96.superlobby.manager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import com.pedrojm96.core.scoreboard.CoreBoard;
import com.pedrojm96.superlobby.SuperLobby;
import com.pedrojm96.superlobby.runnable.BoardAnimationRun;

/**
 * Manages per-player scoreboards (delegated to {@link CoreBoard}) and the board animation task.
 */
public class BoardManager {

	private final SuperLobby plugin;
	private final Map<UUID, CoreBoard> playerBoards = new HashMap<UUID, CoreBoard>();
	private BukkitTask boardAnimationTask;

	public BoardManager(SuperLobby plugin) {
		this.plugin = plugin;
	}

	public Map<UUID, CoreBoard> getPlayerBoards() {
		return this.playerBoards;
	}

	public void startTask() {
		if (this.boardAnimationTask == null || this.boardAnimationTask.isCancelled()) {
			this.boardAnimationTask = new BoardAnimationRun(plugin).runTaskTimer(plugin.getInstance(), 0L, 1L);
		}
	}

	public void stopTask() {
		if (this.boardAnimationTask != null) {
			this.boardAnimationTask.cancel();
			this.boardAnimationTask = null;
		}
	}

	public void applyBoard(Player p) {
		if (p == null || !p.isOnline()) {
			return;
		}
		if (!plugin.configBoard.getBoolean("settings-enable")) {
			clearBoard(p);
			return;
		}
		if (plugin.configBoard.getStringList("settings-world").contains(p.getWorld().getName())) {
			CoreBoard board = new CoreBoard(p, plugin.configBoard.getStringList("settings-title"),
					plugin.configBoard.getInt("settings-update-title"));
			board.setupLines(plugin.configBoard.getConfigurationSection("board"));
			board.show();
			this.playerBoards.put(p.getUniqueId(), board);
		} else {
			clearBoard(p);
		}
	}

	public void clearBoard(Player p) {
		if (p == null) {
			return;
		}
		CoreBoard old = this.playerBoards.remove(p.getUniqueId());
		if (old != null) {
			old.destroy();
		} else if (Bukkit.getScoreboardManager() != null) {
			p.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
		}
	}

	public void removeBoard(UUID uuid) {
		if (uuid != null) {
			CoreBoard old = this.playerBoards.remove(uuid);
			if (old != null) {
				old.destroy();
			}
		}
	}

	public void reload() {
		for (CoreBoard board : this.playerBoards.values()) {
			if (board != null) {
				board.destroy();
			}
		}
		this.playerBoards.clear();
		if (plugin.configBoard.getBoolean("settings-enable")) {
			for (Player p : Bukkit.getOnlinePlayers()) {
				applyBoard(p);
			}
			startTask();
		} else {
			stopTask();
			for (Player p : Bukkit.getOnlinePlayers()) {
				if (Bukkit.getScoreboardManager() != null) {
					p.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
				}
			}
		}
	}

	public void shutdown() {
		stopTask();
		for (CoreBoard board : this.playerBoards.values()) {
			if (board != null) {
				board.destroy();
			}
		}
		this.playerBoards.clear();
	}
}
