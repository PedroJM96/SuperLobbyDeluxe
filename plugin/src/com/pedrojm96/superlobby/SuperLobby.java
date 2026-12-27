package com.pedrojm96.superlobby;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.black_ixx.playerpoints.PlayerPoints;
import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreConfig;
import com.pedrojm96.core.CoreLog;
import com.pedrojm96.core.CoreMaterial;
import com.pedrojm96.core.CorePlugin;
import com.pedrojm96.core.CoreSpigotUpdater;
import com.pedrojm96.core.CoreUtils;
import com.pedrojm96.core.CoreVariables;
import com.pedrojm96.core.CoreVault;
import com.pedrojm96.core.CoreVersion;
import com.pedrojm96.core.CoreViaVersion;
import com.pedrojm96.core.command.CoreCommands;
import com.pedrojm96.core.command.CoreExecuteComands;
import com.pedrojm96.core.command.CoreTabBlocker;
import com.pedrojm96.core.effect.CoreActionBar;
import com.pedrojm96.core.effect.CoreBossBar;
import com.pedrojm96.core.effect.CorePlayerListHeaderFooter;
import com.pedrojm96.core.effect.CoreSoundCompat;
import com.pedrojm96.core.inventory.CoreItem;
import com.pedrojm96.core.inventory.menu.CoreMenu;
import com.pedrojm96.core.libraryloader.CoreLoader;
import com.pedrojm96.core.libraryloader.CoreURLClassLoader;
import com.pedrojm96.core.libraryloader.CoreURLClassLoaderHelper;
import com.pedrojm96.core.libraryloader.LibraryLoader;
import com.pedrojm96.core.scoreboard.CoreBoard;
import com.pedrojm96.superlobby.listener.BlockListener;
import com.pedrojm96.superlobby.listener.ChatListener;
import com.pedrojm96.superlobby.listener.EntityListener;
import com.pedrojm96.superlobby.listener.FirstJoinListener;
import com.pedrojm96.superlobby.listener.OthersListener;
import com.pedrojm96.superlobby.listener.PlayerListener;
import com.pedrojm96.superlobby.listener.ProtectionListener;
import com.pedrojm96.superlobby.manager.BoardManager;
import com.pedrojm96.superlobby.manager.ItemManager;
import com.pedrojm96.superlobby.manager.SpawnManager;
import com.pedrojm96.superlobby.runnable.AlwaysDayNightRun;
import com.pedrojm96.superlobby.runnable.TabUpdateRun;
import com.pedrojm96.superlobby.subcommand.HelpCMD;
import com.pedrojm96.superlobby.subcommand.OpenMenuCMD;
import com.pedrojm96.superlobby.subcommand.ReloadCMD;
import com.pedrojm96.superlobby.subcommand.RemSpawnCMD;
import com.pedrojm96.superlobby.subcommand.SetSpawnCMD;
import com.pedrojm96.superlobby.subcommand.SetSpawnPermissionCMD;
import com.pedrojm96.superlobby.subcommand.SetSpawnRadiusCMD;

public class SuperLobby implements CoreLoader{

	public CoreConfig config;
	public CoreConfig configSpawn;
	public CoreConfig configItem;
	public CoreConfig configChat;
	public CoreConfig configInfoCommands;
	public CoreConfig configCustomEvents;
	public CoreConfig configMenus;
	public CoreConfig configBoard;
	public CoreConfig configAnnouncer;
	public CoreConfig configMessages;
	public CoreConfig configFirstJoin;
	public CoreLog log;
	public PlayerPoints playerPoints = null;
	
	public List<ItemStack> firsjoinkit = new ArrayList<ItemStack>();
	
	public List<InfoCommand> infoCommands = new ArrayList<InfoCommand>();
	public List<CustomEvents> customEvents = new ArrayList<CustomEvents>();
	
	public List<CoreItem> items = new ArrayList<CoreItem>();
	public Map<String, CoreMenu> menus = new HashMap<String, CoreMenu>();
	public Map<UUID, CoreBoard> playerBoards =  new HashMap<UUID, CoreBoard>();
	
	public Map<String, Spawns> spawnss =  new HashMap<String, Spawns>();
	private final Set<String> registeredDynamicCommands = new HashSet<String>();
	private BukkitTask alwaysDayNightTask;
	private BukkitTask tabUpdateTask;
	private CoreTabBlocker tabBlocker;
	public Material jumpPadMaterial;
	public Sound jumpPadSound;

	private final SpawnManager spawnManager;
	private final BoardManager boardManager;
	private final ItemManager itemManager;
	
	public Announcer announcer;
	
	public final JavaPlugin instance;
	public final CorePlugin loader;
	public  static SuperLobby plugin;
	private final CoreURLClassLoaderHelper classPathAppender;
	
	public int spawns = 0;
	
	
	public SuperLobby(CorePlugin loader) {
		this.loader = loader;
        this.instance = loader.getInstance();
        this.log = loader.getLog();
        this.classPathAppender = new CoreURLClassLoader(getClass().getClassLoader());
        this.spawnManager = new SpawnManager(this);
        this.boardManager = new BoardManager(this);
        this.itemManager = new ItemManager(this);
        this.playerBoards = this.boardManager.getPlayerBoards();
    }

	public SpawnManager getSpawnManager() {
		return this.spawnManager;
	}

	public BoardManager getBoardManager() {
		return this.boardManager;
	}

	public CoreTabBlocker getTabBlocker() {
		return this.tabBlocker;
	}

	public void reloadTabComplete() {
		if (this.tabBlocker != null) {
			this.tabBlocker.updateConfig(
					this.config.getBoolean("disable-tab-complete.enable"),
					this.config.getString("disable-tab-complete.bypass"),
					true,
					this.config.getStringList("disable-tab-complete.whitelist"));
		}
	}

	public ItemManager getItemManager() {
		return this.itemManager;
	}
	
	
	
	public void banner() {
		this.log.line();
		this.log.println("   _____                       _           _     _           ");
		this.log.println("  / ____|                     | |         | |   | |          ");
		this.log.println(" | (___  _   _ _ __   ___ _ __| |     ___ | |__ | |__  _   _ ");
		this.log.println("  \\___ \\| | | | '_ \\ / _ \\ '__| |    / _ \\| '_ \\| '_ \\| | | |");
		this.log.println("  ____) | |_| | |_) |  __/ |  | |___| (_) | |_) | |_) | |_| |");
		this.log.println(" |_____/ \\__,_| .__/ \\___|_|  |______\\___/|_.__/|_.__/ \\__, |");
		this.log.println("              | |                                       __/ |");
		this.log.println("              |_|                                      |___/ ");
		this.log.println("    ");
		this.log.line();
	}

	
	 public void loadDependencies(){
		 this.log.info("Loading Libraries...");
		 LibraryLoader lib = new LibraryLoader(this.classPathAppender, this.log,this.loader);
		 try {
			  lib.loadLib( "commons-lang", "commons-lang", "2.6");
			  lib.loadLib( "commons-codec", "commons-codec", "1.15");
			  lib.loadLib( "com.google.code.gson", "gson", "2.9.0");
		     
		 } catch (IOException e) {
		      e.printStackTrace();
		 } 
	 }
	 
	 

	public void onEnable() {
		plugin = this;
		this.log = this.loader.getLog();
		banner();
		this.log.info("Deluxe Version: V" + this.instance.getDescription().getVersion());
		this.log.info("Plugin Create by PedroJM96.");
		loadDependencies();
		
		/******************************************************************************************************************
		 *                                      Carga de configuracion                                                    *
		 ******************************************************************************************************************/
		this.log.info("Loading configuration...");
		FileConfiguration oldconfig = new YamlConfiguration();
		File oldfile = new File(this.instance.getDataFolder(),"config.yml");
		
		File backfile = new File(this.instance.getDataFolder(),"old-config.yml");
		
		if(oldfile.exists()) {
			try {
				oldconfig.load(oldfile);
			} catch (InvalidConfigurationException e) {
				log.error("&cError on loaded old config.yml.",e);
			}catch (IOException e) {
				log.error("&cError on loaded old config.yml.",e);
			}
			if(!oldconfig.getBoolean("newconfig")) {
				try {
					oldconfig.save(backfile);
				} catch (IOException e) {
					// TODO Auto-generated catch block
					log.error("Error on save old-config.yml.",e);
				}
				oldfile.delete();
			}	
		}
		this.config = new CoreConfig(this.instance,"config",this.log,this.instance.getResource("config.yml"),true);
		log.seDebug(this.config.getBoolean("debug"));
		loadJumpPadConfig();
		loadMessages();
		AllString.load(this.config, this.configMessages);
		this.configSpawn = new CoreConfig(this.instance,"spawn",this.log,this.instance.getResource("spawn.yml"),false);
		loadSpawn();
		this.configChat = new CoreConfig(this.instance,"chat",this.log,this.instance.getResource("chat.yml"),false);
		this.configInfoCommands = new CoreConfig(this.instance,"infocommands",this.log,this.instance.getResource("infocommands.yml"),false);
		loadInfoCommands();
		this.configCustomEvents = new CoreConfig(this.instance,"customevents",this.log,this.instance.getResource("customevents.yml"),false);
		loadCustomEvents();
		this.configItem = new CoreConfig(this.instance,"items",this.log,this.instance.getResource("items.yml"),false);
		loadItems();
		this.configMenus = new CoreConfig(this.instance,"menus",this.log,this.instance.getResource("menus.yml"),false);
		loadMenus();
		this.configBoard = new CoreConfig(this.instance,"board",this.log,this.instance.getResource("board.yml"),false);
		this.configAnnouncer = new CoreConfig(this.instance,"announcer",this.log,this.instance.getResource("announcer.yml"),false);
		
		this.configFirstJoin = new CoreConfig(this.instance,"firstjoin",this.log,this.instance.getResource("firstjoin.yml"),true);
		loadFirsJoinKit();
		/******************************************************************************************************************
		 *                                  Regsitro de canal de mensaje para bungeecord                                  *
		 ******************************************************************************************************************/
		Bukkit.getMessenger().registerOutgoingPluginChannel(this.instance, "BungeeCord");
		/******************************************************************************************************************
		 *                                          Registro de comandos                                                  *
		 ******************************************************************************************************************/
		this.log.info("Register commands...");
		SuperLobbyCMD mainCommand = new SuperLobbyCMD(this);
		mainCommand.addSubCommand(Arrays.asList("setspawn"), new SetSpawnCMD(this));
		mainCommand.addSubCommand(Arrays.asList("setspawnpermission"), new SetSpawnPermissionCMD(this));
		mainCommand.addSubCommand(Arrays.asList("setspawnradius"), new SetSpawnRadiusCMD(this));
		mainCommand.addSubCommand(Arrays.asList("remspawn"), new RemSpawnCMD(this));
		mainCommand.addSubCommand(Arrays.asList("reload"), new ReloadCMD(this));
		mainCommand.addSubCommand(Arrays.asList("help","?"), new HelpCMD(this));
		mainCommand.addSubCommand(Arrays.asList("openmenu"), new OpenMenuCMD(this));
		CoreCommands.registerCommand(mainCommand, this.loader);
		
		if(plugin.config.getBoolean("command-spawn")) {
			CommandsSpawn commandSpawn = new CommandsSpawn(this);
			CoreCommands.registerCommand(commandSpawn, this.loader);
		}
		
		/******************************************************************************************************************
		 *                                          Registro de eventos                                                   *
		 ******************************************************************************************************************/
		PluginManager pm = this.instance.getServer().getPluginManager();
		pm.registerEvents(new PlayerListener(this), this.instance);
		pm.registerEvents(new ChatListener(this), this.instance);
		pm.registerEvents(new ProtectionListener(this), this.instance);
		pm.registerEvents(new FirstJoinListener(this), this.instance);
		pm.registerEvents(new BlockListener(this), this.instance);
		pm.registerEvents(new EntityListener(this), this.instance);
		pm.registerEvents(new OthersListener(this), this.instance);
		
		this.alwaysDayNightTask = new AlwaysDayNightRun(this).runTaskTimer(this.instance, 20L, 200L);
		CoreVariables.iniUcode();
		CoreVault.setupAll();
		CoreVault.hookCoreServices();
		if (CoreVault.hasPermissions()) {
			log.alert("Hooked Vault Permissions");
		}
		if (CoreVault.hasChat()) {
			log.alert("Hooked Vault Chat");
		}
		if (CoreVault.hasEconomy()) {
			log.alert("Hooked Vault economy");
		}
		this.playerPoints = setupPlayerPoints();
		if(this.playerPoints != null) {
			log.alert("Hooked PlayerPoints");
			CoreExecuteComands.playerPoints(playerPoints);
		}
		
		this.tabBlocker = new CoreTabBlocker(
				this.loader,
				config.getBoolean("disable-tab-complete.enable"),
				config.getString("disable-tab-complete.bypass"),
				true,
				config.getStringList("disable-tab-complete.whitelist"));
		this.tabBlocker.enable();
		
		if(config.getBoolean("disable-achievements")) {
			hideAdvancementsFor();
		}
		
		if(Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")){
			log.alert("Hooked PlaceholderAPI");
			CoreVariables.placeholderAPI(true);
		}
		if(CoreViaVersion.Setup()) {
			log.alert("Hooked ViaVersion");
			
		}
		if(config.getInt("join-tab.update") > 0){
			long pe = config.getInt("join-tab.update");
			this.tabUpdateTask = new TabUpdateRun(this).runTaskTimer(this.instance, 0L, pe);
		}
		if(this.configBoard.getBoolean("settings-enable")){
			startBoardTask();
		}
		this.announcer = new Announcer(this);
		@SuppressWarnings("unused")
		Metrics metrics = new Metrics(this.instance,457);
		checkForUpdates();
		log.info("&7A total of &b"+ menus.size() +" &7menus were loaded.");
		this.log.line();
	}
	
	
	
	private void hideAdvancementsFor() {
		if(CoreVersion.getVersion().esMenorIgual(CoreVersion.v1_10_x)) {
			Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "gamerule announceAdvancements false");
		}else {
			for(World world : Bukkit.getWorlds()) {
				CoreUtils.setGameRule(world, "announceAdvancements", false);
			}
		}
        log.info("&7Achievements are now hidden.");
    }
	
	public void loadFirsJoinKit() {
		this.itemManager.loadFirstJoinKit();
	}
	
	
	
	public ItemStack getBook(Player player) {
	    ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
	    BookMeta meta = (BookMeta)book.getItemMeta();
	    if (meta == null) {
	    	return null; 
	    }
	      
	    List<String> coloredPages = new ArrayList<String>();
	    
	    for (String page : this.configFirstJoin.getStringList("written-books.pages")) {
	    	page = CoreVariables.replace(page, player);
	    	coloredPages.add(page);
	    } 
	    meta.setPages(coloredPages);
	    meta.setTitle(CoreColor.colorCodes(this.configFirstJoin.getString("written-books.title")));
	    meta.setDisplayName(CoreColor.colorCodes(this.configFirstJoin.getString("written-books.name")));
	    meta.setAuthor(player.getName());
	    book.setItemMeta(meta);
	    return book;
	  }
	
	
	public void startBoardTask() {
		this.boardManager.startTask();
	}

	public void stopBoardTask() {
		this.boardManager.stopTask();
	}

	public InfoCommand getInfoCommand(String commandName) {
		if (commandName == null) {
			return null;
		}
		for (InfoCommand ic : this.infoCommands) {
			if (ic.getCommand() != null && ic.getCommand().equalsIgnoreCase(commandName)) {
				return ic;
			}
		}
		return null;
	}

	public void loadJumpPadConfig() {
		this.jumpPadMaterial = null;
		this.jumpPadSound = null;
		if (this.config == null) {
			return;
		}
		String plateBlock = this.config.getString("jump-pads.plate-block");
		if (plateBlock != null && !plateBlock.trim().isEmpty()) {
			this.jumpPadMaterial = CoreMaterial.matchMaterial(plateBlock);
		}
		if (this.jumpPadMaterial == null) {
			String plateBlockOld = this.config.getString("jump-pads.plate-block-old");
			if (plateBlockOld != null && !plateBlockOld.trim().isEmpty()) {
				this.jumpPadMaterial = CoreMaterial.matchMaterial(plateBlockOld);
			}
		}

		String soundName = this.config.getString("jump-pads.sound");
		if (soundName != null && !soundName.trim().isEmpty()) {
			this.jumpPadSound = CoreSoundCompat.resolve(soundName);
		}
		if (this.jumpPadSound == null) {
			String soundOld = this.config.getString("jump-pads.sound-old");
			if (soundOld != null && !soundOld.trim().isEmpty()) {
				this.jumpPadSound = CoreSoundCompat.resolve(soundOld);
			}
		}
	}

	@Override
    public void onDisable() {
		if (this.alwaysDayNightTask != null) {
			this.alwaysDayNightTask.cancel();
			this.alwaysDayNightTask = null;
		}
		if (this.tabUpdateTask != null) {
			this.tabUpdateTask.cancel();
			this.tabUpdateTask = null;
		}
		this.boardManager.shutdown();
		if (this.announcer != null) {
			this.announcer.cancelAll();
		}
		CoreBossBar.canselAll();
		CoreActionBar.cancelAll();
		Bukkit.getMessenger().unregisterOutgoingPluginChannel(this.instance, "BungeeCord");
		if (this.tabBlocker != null) {
			this.tabBlocker.disable();
			this.tabBlocker = null;
		}
		CoreVault.reset();
    }
	
	
	public void checkForUpdates() {
		if(config.getBoolean("update-check")){
			new BukkitRunnable() {
				public void run() {
					CoreSpigotUpdater updater = new CoreSpigotUpdater(instance, 20400);
		        	try {
		                if (updater.checkForUpdates()) {
		                	log.alert("An update was found! for SuperLobby. Please update to recieve latest version. download: " + updater.getResourceURL());
		                }	
		            } catch (Exception e) {
		            	
		            	log.error("Failed to check for a update on spigot.");
		            }
				}
        		
        	}.runTaskAsynchronously(this.instance);
        	
        	
        } 
    }
	
	
	

	public void loadSpawn() {
		this.spawnManager.load();
	}
	
	public void teleportToSpawn(final Player p) {
		this.spawnManager.teleportToSpawn(p);
	}
	
	public void teleportToSpawn(final Player p, String name) {
		this.spawnManager.teleportToSpawn(p, name);
	}
	
	
	public Spawn getSpawn(String name) {
		return this.spawnManager.getSpawn(name);
	}
	
	public void loadMenus(){
		menus = new HashMap<String, CoreMenu>();
		Set<String> keymenu =  configMenus.getKeys(false);
		for (String nodomenu : keymenu){
			ConfigurationSection sectionmenu = configMenus.getConfigurationSection(nodomenu);
			if (sectionmenu == null) {
				continue;
			}
			CoreMenu menu = new CoreMenu(sectionmenu.getString("settings-name"),sectionmenu.getConfigurationSection("items"),this.loader);
			menu.setPerm(sectionmenu.getString("settings-permission"));
			menu.setRows(sectionmenu.getInt("settings-rows"));
			menu.setCommands(sectionmenu.getString("settings-open-commands"));
			menu.setSound(sectionmenu.getString("settings-open-sound"));
			menu.setGlassEnable(sectionmenu.getBoolean("settings-glass-enable"));
			menu.setGlasscolor(sectionmenu.getInt("settings-glass-color"));
			if ((sectionmenu.isSet("settings-worlds")) && (sectionmenu.isList("settings-worlds"))) {
				menu.setWorlds(sectionmenu.getStringList("settings-worlds"));
	        }
			String sw = sectionmenu.getString("settings-world");
			if (sw != null && !sw.isEmpty()) {
				menu.setWorld(sw);
	        }
			
			menu.load("https://pedrojm96.com/minecraft-plugin/superlobbydeluxe/sl-menus-yml/");
			menus.put(nodomenu, menu);
			
			if(this.config.getBoolean("menu") && menu.getCommands() != null && !menu.getCommands().trim().isEmpty()) {
				String cmdKey = menu.getCommands().trim().toLowerCase();
				if (registeredDynamicCommands.add(cmdKey)) {
					CommandsMenu cm = new CommandsMenu(this,nodomenu);
		    		CoreCommands.registerCommand(cm, this.loader);	
				}
			 }
	
		}	
	}
	
	
	
	public void loadItems(){
		this.itemManager.loadItems();
	}
	public void loadInfoCommands(){
		this.infoCommands = new ArrayList<InfoCommand>();
		Set<String> key = configInfoCommands.getKeys(false);
		for(String nodo: key){
			ConfigurationSection a = configInfoCommands.getConfigurationSection(nodo);
			if (a == null) {
				continue;
			}
			if (!a.isSet("command"))
			{
				log.alert("InfoCommands: The nodo " + nodo + " has no command!");
				continue;
			}
			
			if ((a.isSet("info")) && (a.isList("info"))) {
				InfoCommand infoc = new InfoCommand(a.getString("command"));
				infoc.setPermission(a.getString("permission"));
				List<String> lista = a.getStringList("info");
				infoc.setInfo(lista);
				infoCommands.add(infoc);
				if(config.getBoolean("info-commands") && infoc.getCommand() != null && !infoc.getCommand().trim().isEmpty()) {
					String cmdKey = infoc.getCommand().trim().toLowerCase();
					if (registeredDynamicCommands.add(cmdKey)) {
						 CommandsInfo cm = new CommandsInfo(this,infoc);
				    	 CoreCommands.registerCommand(cm, this.loader);	
					}
				}
			}else {
				log.alert("InfoCommands: The nodo " + nodo + " has no info!");
			}
			
			
		}
	}
	public void loadCustomEvents(){
		customEvents = new ArrayList<CustomEvents>();
		Set<String> key = configCustomEvents.getKeys(false);
		for(String nodo: key){
			ConfigurationSection a = configCustomEvents.getConfigurationSection(nodo);
			if (a == null) {
				continue;
			}
			if (!a.isSet("permission"))
			{
				log.alert("CustomEvents: The customjoin " + nodo + " has no permission!");
			}
			CustomEvents cj = new CustomEvents(a.getString("permission"),this.instance);
			if (a.isSet("join-message")){
				cj.setJoinMessage(a.getString("join-message"));
			}
			if (a.isSet("quit-message")){
				cj.setQuitMessage(a.getString("quit-message"));
			}
			if (a.isSet("join-firework")){
				cj.setJoinFirework(a.getString("join-firework"));
			}
			
			if (a.isSet("join-sound-old")){
				String soundOld = a.getString("join-sound-old");
				if (soundOld != null && (CoreSoundCompat.exists(soundOld) || soundOld.equalsIgnoreCase("random"))) {
					cj.setJoinSound(soundOld);
				} else if (a.isSet("join-sound")) {
					cj.setJoinSound(a.getString("join-sound"));
				}
			}else if (a.isSet("join-sound")){
				cj.setJoinSound(a.getString("join-sound"));
			}
			
			if(a.isSet("join-sound-global")) {
				cj.setJoinSoundGlobal(a.getBoolean("join-sound-global"));
			}
			if (a.isSet("join-gamemode")){
				cj.setJoinGamemode(a.getString("join-gamemode"));
			}
			if (a.isSet("join-comands")){
				cj.setJoinComands(a.getStringList("join-comands"));
			}
			customEvents.add(cj);      
		}
	}
	
	
	public PlayerPoints setupPlayerPoints()
	{
		if (Bukkit.getPluginManager().getPlugin("PlayerPoints") == null) {
	    	return null;
	    }
		PlayerPoints pointsPlugin = (PlayerPoints)Bukkit.getPluginManager().getPlugin("PlayerPoints");
	    return pointsPlugin;
	}
	
	
	
	
	public void loadMessages(){
		String lang = config.getString("messages");
		String m = (lang != null) ? lang.toUpperCase() : "EN";
		if("EN".equals(m)) {
			this.configMessages = new CoreConfig(this.instance,"messages_EN",this.log,this.instance.getResource("messages_EN.yml"),true);
		}else if("ES".equals(m)) {
			this.configMessages = new CoreConfig(this.instance,"messages_ES",this.log,this.instance.getResource("messages_ES.yml"),true);
		}else if("NL".equals(m)) {
			this.configMessages = new CoreConfig(this.instance,"messages_NL",this.log,this.instance.getResource("messages_NL.yml"),true);
		}else if("ZH".equals(m)) {
			this.configMessages = new CoreConfig(this.instance,"messages_ZH",this.log,this.instance.getResource("messages_ZH.yml"),true);
		}else if("RU".equals(m)) {
			this.configMessages = new CoreConfig(this.instance,"messages_RU",this.log,this.instance.getResource("messages_RU.yml"),true);
		}else {
			this.configMessages = new CoreConfig(this.instance,"messages_EN",this.log,this.instance.getResource("messages_EN.yml"),true);
		}
	}
	
	public void reloadTab(){
		if (this.config.getBoolean("join-tab.enable")){
			for(Player p : Bukkit.getOnlinePlayers()){
				String h = this.config.getString("join-tab.header");
				h = CoreVariables.replace(h, p);
				String f = this.config.getString("join-tab.footer");
				f = CoreVariables.replace(f, p);
				CorePlayerListHeaderFooter.sendHeaderFooter(p, h, f);
			}
		}
	}
	
	public void reloadItems(){
		this.itemManager.reloadItems();
	}
	
	
	public boolean isWorldRadius(Location check,String path) {
		return this.spawnManager.isWorldRadius(check, path);
	}
	
	
	public  boolean isInSpawnRadius(Location check) {
		return this.spawnManager.isInSpawnRadius(check);
	}
	
	public static boolean isInRadius(Location check, Location start, double radius) {
		return SpawnManager.isInRadius(check, start, radius);
	}

	public CoreLog getLog() {
		// TODO Auto-generated method stub
		return this.log;
	}

	public JavaPlugin getInstance() {
		// TODO Auto-generated method stub
		return this.loader.getInstance();
	}



	@Override
	public void onLoad() {
		// TODO Auto-generated method stub
		
	}
	
}
