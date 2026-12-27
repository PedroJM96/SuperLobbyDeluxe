package com.pedrojm96.superlobby.subcommand;

import java.util.List;

import org.bukkit.command.CommandSender;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreConfig;
import com.pedrojm96.core.command.CoreSubCommand;
import com.pedrojm96.core.effect.CoreBossBar;
import com.pedrojm96.superlobby.AllString;
import com.pedrojm96.superlobby.SuperLobby;


public class ReloadCMD extends CoreSubCommand{

	private SuperLobby plugin;
	
	public ReloadCMD(SuperLobby plugin) {
		this.plugin = plugin;
		this.plugin.log.info("Register sub-command reload");
	}
	
	
	@Override
	public boolean onSubCommand(CommandSender sender, String[] args) {
		CoreBossBar.canselAll();
		plugin.config = new CoreConfig(plugin.getInstance(),"config",plugin.log,plugin.getInstance().getResource("config.yml"),true);
		plugin.loadJumpPadConfig();
		plugin.reloadTabComplete();
		plugin.reloadTab();
		plugin.loadMessages();
		AllString.load(plugin.config, plugin.configMessages);
		plugin.configItem = new CoreConfig(plugin.getInstance(),"items",plugin.log,plugin.getInstance().getResource("items.yml"),false);
		plugin.loadItems();
		plugin.reloadItems();
		plugin.configMenus = new CoreConfig(plugin.getInstance(),"menus",plugin.log,plugin.getInstance().getResource("menus.yml"),false);
		plugin.loadMenus();
		plugin.configSpawn = new CoreConfig(plugin.getInstance(),"spawn",plugin.log,plugin.getInstance().getResource("spawn.yml"),false);
		plugin.loadSpawn();
		plugin.configChat = new CoreConfig(plugin.getInstance(),"chat",plugin.log,plugin.getInstance().getResource("chat.yml"),false);
		plugin.configInfoCommands = new CoreConfig(plugin.getInstance(),"infocommands",plugin.log,plugin.getInstance().getResource("infocommands.yml"),false);
		plugin.loadInfoCommands();
		plugin.configCustomEvents = new CoreConfig(plugin.getInstance(),"customevents",plugin.log,plugin.getInstance().getResource("customevents.yml"),false);
		plugin.loadCustomEvents();
		plugin.configAnnouncer = new CoreConfig(plugin.getInstance(),"announcer",plugin.log,plugin.getInstance().getResource("announcer.yml"),false);
		plugin.announcer.reload();
		
		plugin.configFirstJoin = new CoreConfig(plugin.getInstance(),"firstjoin",plugin.log,plugin.getInstance().getResource("firstjoin.yml"),true);
		plugin.loadFirsJoinKit();
		plugin.configBoard = new CoreConfig(plugin.getInstance(),"board",plugin.log,plugin.getInstance().getResource("board.yml"),false);
		plugin.getBoardManager().reload();
		CoreColor.message(sender,AllString.prefix + AllString.config_loaded);
		return true;
	}

	@Override
	public String getErrorNoPermission() {
		// TODO Auto-generated method stub
		return AllString.prefix + AllString.error_no_permission;
	}

	@Override
	public String getPerm() {
		// TODO Auto-generated method stub
		return "superlobby.admin";
	}





	@Override
	public List<String> onCustomTabComplete(CommandSender sender, List<String> list, String[] args) {
		// TODO Auto-generated method stub
		return null;
	}

}
