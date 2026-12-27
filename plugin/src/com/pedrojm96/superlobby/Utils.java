package com.pedrojm96.superlobby;

import org.bukkit.entity.Player;

import com.pedrojm96.core.CoreVault;

public class Utils {

	public static void setMoney(double money, Player p, SuperLobby plugin) {
		CoreVault.setBalance(p, money);
	}
}
