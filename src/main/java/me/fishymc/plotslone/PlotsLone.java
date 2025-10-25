package me.fishymc.plotslone;

import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import me.fishymc.plotslone.commands.PlotCommand;
import me.fishymc.plotslone.commands.PlotTabCompleter;
import me.fishymc.plotslone.data.DataManager;
import me.fishymc.plotslone.listeners.*;
import me.fishymc.plotslone.managers.*;
import me.fishymc.plotslone.tasks.ExpirationTask;
import me.fishymc.plotslone.tasks.SignUpdateTask;
import me.fishymc.plotslone.utils.MessageUtil;
import me.fishymc.plotslone.utils.DebugManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public class PlotsLone extends JavaPlugin {

    private static PlotsLone instance;
    private PlotManager plotManager;
    private CurrencyManager currencyManager;
    private SelectionManager selectionManager;
    private BorderManager borderManager;
    private DataManager dataManager;
    private MessageUtil messageUtil;
    private VisitorTracker visitorTracker;
    private RatingManager ratingManager;
    private DebugManager debugManager;

    private boolean worldGuardEnabled = false;
    private boolean worldEditEnabled = false;

    @Override
    public void onEnable() {
        instance = this;
        if (!checkDependencies()) {
            getLogger().severe("═══════════════════════════════════════════════════");
            getLogger().severe("ERROR: Required dependencies not found!");
            getLogger().severe("═══════════════════════════════════════════════════");
            if (!worldGuardEnabled) {
                getLogger().severe("✘ WorldGuard not found!");
                getLogger().severe("  Download: https://dev.bukkit.org/projects/worldguard");
                getLogger().severe("  Required Version: 7.0.9+");
            }
            if (!worldEditEnabled) {
                getLogger().severe("✘ WorldEdit not found!");
                getLogger().severe("  Download: https://dev.bukkit.org/projects/worldedit");
                getLogger().severe("  Required Version: 7.3.0+");
            }
            getLogger().severe("═══════════════════════════════════════════════════");
            getLogger().severe("PlotsLone will now disable itself.");
            getLogger().severe("═══════════════════════════════════════════════════");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        getLogger().info("═══════════════════════════════════════════════════");
        getLogger().info("Loading PlotsLone v" + getDescription().getVersion());
        getLogger().info("Authors: Fishy__MC and SamisMC");
        getLogger().info("═══════════════════════════════════════════════════");
        saveDefaultConfig();
        messageUtil = new MessageUtil(this);
        dataManager = new DataManager(this);
        plotManager = new PlotManager(this);
        currencyManager = new CurrencyManager(this);
        selectionManager = new SelectionManager(this);
        borderManager = new BorderManager(this);
        visitorTracker = new VisitorTracker(this);
        ratingManager = new RatingManager(this);
        debugManager = new DebugManager(this);
        dataManager.loadData();
        PlotCommand plotCommand = new PlotCommand(this);
        getCommand("plotslone").setExecutor(plotCommand);
        getCommand("plotslone").setTabCompleter(new PlotTabCompleter(this));
        registerListeners();
        startTasks();

        getLogger().info("✔ WorldGuard hooked successfully!");
        getLogger().info("✔ WorldEdit hooked successfully!");
        getLogger().info("✔ Loaded " + plotManager.getPlots().size() + " plots from storage");
        getLogger().info("═══════════════════════════════════════════════════");
        getLogger().info("PlotsLone enabled successfully!");
        getLogger().info("═══════════════════════════════════════════════════");
    }

    @Override
    public void onDisable() {
        if (dataManager != null) {
            dataManager.saveData();
        }

        if (borderManager != null) {
            borderManager.shutdown();
        }

        getLogger().info("PlotsLone disabled successfully!");
    }

    private boolean checkDependencies() {
        Plugin worldGuard = Bukkit.getPluginManager().getPlugin("WorldGuard");
        if (worldGuard != null && worldGuard.isEnabled()) {
            try {
                RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
                worldGuardEnabled = true;
            } catch (Exception e) {
                getLogger().severe("WorldGuard is installed but API initialization failed!");
                e.printStackTrace();
                worldGuardEnabled = false;
            }
        }
        Plugin worldEdit = Bukkit.getPluginManager().getPlugin("WorldEdit");
        if (worldEdit != null && worldEdit.isEnabled()) {
            worldEditEnabled = true;
        }

        return worldGuardEnabled && worldEditEnabled;
    }

    private void registerListeners() {
        Bukkit.getPluginManager().registerEvents(new SelectionListener(this), this);
        Bukkit.getPluginManager().registerEvents(new SignListener(this), this);
        Bukkit.getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        Bukkit.getPluginManager().registerEvents(new RegionProtectionListener(this), this);
    }

    private void startTasks() {
        int checkInterval = getConfig().getInt("time-check.check-interval", 1);
        new ExpirationTask(this).runTaskTimer(this, 20L * 60L, 20L * 60L * checkInterval);
        if (getConfig().getBoolean("sign.auto-update", true)) {
            new SignUpdateTask(this).runTaskTimer(this, 20L * 60L, 20L * 60L);
        }
        int saveInterval = getConfig().getInt("storage.save-interval", 5);
        Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> {
            dataManager.saveData();
        }, 20L * 60L * saveInterval, 20L * 60L * saveInterval);
    }
    public static PlotsLone getInstance() {
        return instance;
    }

    public PlotManager getPlotManager() {
        return plotManager;
    }

    public CurrencyManager getCurrencyManager() {
        return currencyManager;
    }

    public SelectionManager getSelectionManager() {
        return selectionManager;
    }

    public BorderManager getBorderManager() {
        return borderManager;
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    public MessageUtil getMessageUtil() {
        return messageUtil;
    }

    public RatingManager getRatingManager() {
        return ratingManager;
    }

    public VisitorTracker getVisitorTracker() {
        return visitorTracker;
    }

    public boolean isWorldGuardEnabled() {
        return worldGuardEnabled;
    }

    public boolean isWorldEditEnabled() {
        return worldEditEnabled;
    }
    public DebugManager getDebugManager() {
        return debugManager;
    }
}