package com.pedrojm96.superlobby;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.scheduler.BukkitTask;

import com.pedrojm96.superlobby.runnable.ActionbarAnnouncerRun;
import com.pedrojm96.superlobby.runnable.BossbarAnnouncerRun;
import com.pedrojm96.superlobby.runnable.MessageAnnouncerRun;
import com.pedrojm96.superlobby.runnable.TitlesAnnouncerRun;

public class Announcer {

	private SuperLobby plugin;

	private final List<BukkitTask> tasks = new ArrayList<BukkitTask>();

	public Announcer(SuperLobby plugin) {
		this.plugin = plugin;
		startTasks();
	}

	private void startTasks() {
		//Messages
		if(plugin.configAnnouncer.getBoolean("message.enable")) {
			int interval = plugin.configAnnouncer.getInt("message.interval");
			tasks.add(new MessageAnnouncerRun(plugin).runTaskTimer(plugin.getInstance(), 0L, interval));
		}
		//BossBar Anunciador mensajes automáticos del bossbar.
		if(plugin.configAnnouncer.getBoolean("bossbar.enable")) {
			int interval = plugin.configAnnouncer.getInt("bossbar.interval");
			tasks.add(new BossbarAnnouncerRun(plugin).runTaskTimer(plugin.getInstance(), 0L, interval));
		}
		//Titles
		if(plugin.configAnnouncer.getBoolean("titles.enable")) {
			int interval = plugin.configAnnouncer.getInt("titles.interval");
			tasks.add(new TitlesAnnouncerRun(plugin).runTaskTimer(plugin.getInstance(), 0L, interval));
		}
		//Actionbar
		if(plugin.configAnnouncer.getBoolean("actionbar.enable")) {
			int interval = plugin.configAnnouncer.getInt("actionbar.interval");
			tasks.add(new ActionbarAnnouncerRun(plugin).runTaskTimer(plugin.getInstance(), 0L, interval));
		}
	}

	public void reload() {
		cancelAll();
		startTasks();
	}

	public void cancelAll() {
		for(BukkitTask task : tasks) {
			if (task != null) {
				task.cancel();
			}
		}
		tasks.clear();
	}
}
