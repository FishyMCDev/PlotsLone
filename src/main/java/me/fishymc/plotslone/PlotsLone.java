package me.fishymc.plotslone;

import com.google.gson.Gson;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.PluginManager;
import com.sk89q.worldguard.WorldGuard;
import me.fishymc.plotslone.managers.*;
import me.fishymc.plotslone.data.*;
import me.fishymc.plotslone.listeners.*;
import me.fishymc.plotslone.utils.*;
import me.fishymc.plotslone.listeners.*;
import me.fishymc.plotslone.commands.*;
import me.fishymc.plotslone.tasks.*;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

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
    private VaultIntegration vaultIntegration;

    private boolean worldGuardEnabled = false;
    private boolean worldEditEnabled  = false;

    private static final String PRODUCT_NAME = "PlotsLone";
    private static final String LICENSE_URL = "https://studio.literaluu.xyz/api/license/verify";
    private static final String SUPPORT_LINK = "https://discord.gg/YkbUNqaPTx";
    private final Gson gson = new Gson();

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        if (!verifyLicense()) {
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        if (!checkDependencies()) {
            getLogger().severe("═══════════════════════════════════════════════════");
            getLogger().severe("ERROR: Required dependencies not found!");
            getLogger().severe("═══════════════════════════════════════════════════");
            if (!worldGuardEnabled) {
                getLogger().severe("✘ WorldGuard not found!");
            }
            if (!worldEditEnabled) {
                getLogger().severe("✘ WorldEdit not found!");
            }
            getLogger().severe("═══════════════════════════════════════════════════");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        vaultIntegration = new VaultIntegration();
        messageUtil      = new MessageUtil(this);

        plotManager      = new PlotManager(this);
        currencyManager  = new CurrencyManager(this);
        selectionManager = new SelectionManager(this);
        borderManager    = new BorderManager(this);
        visitorTracker   = new VisitorTracker(this);
        ratingManager    = new RatingManager(this);

        registerListeners();

        dataManager      = new DataManager(this);
        dataManager.loadData();

        PlotCommand plotCommand = new PlotCommand(this);
        getCommand("plotslone").setExecutor(plotCommand);
        getCommand("plotslone").setTabCompleter(new PlotTabCompleter(this));

        startTasks();

        getLogger().info("═══════════════════════════════════════════════════");
        getLogger().info("✔ WorldGuard hooked successfully!");
        getLogger().info("✔ WorldEdit hooked successfully!");
        getLogger().info("✔ Loaded " + plotManager.getPlots().size() + " plots from storage");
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

    private boolean verifyLicense() {
        String key = getConfig().getString("license-key", "");

        if (key == null || key.isBlank() || key.equals("PUT-YOUR-KEY-HERE")) {
            getLogger().severe("═══════════════════════════════════════════════════");
            getLogger().severe("NO LICENSE KEY SET");
            getLogger().severe("Add your license key to config.yml under 'license-key'");
            getLogger().severe("Need a key or having issues? Join support: " + SUPPORT_LINK);
            getLogger().severe("═══════════════════════════════════════════════════");
            return false;
        }

        try {
            String url = LICENSE_URL
                    + "?key=" + URLEncoder.encode(key, StandardCharsets.UTF_8)
                    + "&product=" + URLEncoder.encode(PRODUCT_NAME, StandardCharsets.UTF_8);

            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            int status = conn.getResponseCode();
            if (status != 200) {
                getLogger().severe("═══════════════════════════════════════════════════");
                getLogger().severe("LICENSE SERVER ERROR (HTTP " + status + ")");
                getLogger().severe("Could not reach the license server right now.");
                getLogger().severe("If this keeps happening, join support: " + SUPPORT_LINK);
                getLogger().severe("═══════════════════════════════════════════════════");
                return false;
            }

            LicenseResponse response;
            try (InputStreamReader reader = new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)) {
                response = gson.fromJson(reader, LicenseResponse.class);
            }

            if (response == null) {
                getLogger().severe("═══════════════════════════════════════════════════");
                getLogger().severe("EMPTY RESPONSE FROM LICENSE SERVER");
                getLogger().severe("Join support if this persists: " + SUPPORT_LINK);
                getLogger().severe("═══════════════════════════════════════════════════");
                return false;
            }

            if (response.valid) {
                if ("never".equalsIgnoreCase(response.expiration)) {
                    getLogger().info("═══════════════════════════════════════════════════");
                    getLogger().info("✔ LICENSE VALID (Lifetime)");
                    getLogger().info("═══════════════════════════════════════════════════");
                } else {
                    getLogger().info("═══════════════════════════════════════════════════");
                    getLogger().info("✔ LICENSE VALID");
                    getLogger().info("Expires: " + response.expiration);
                    getLogger().info("═══════════════════════════════════════════════════");
                }
                return true;
            }

            String msg = response.message != null ? response.message.toLowerCase() : "";

            if (msg.contains("expired")) {
                getLogger().severe("═══════════════════════════════════════════════════");
                getLogger().severe("LICENSE EXPIRED");
                getLogger().severe("Your license expired on: " + response.expiration);
                getLogger().severe("Renew or get help here: " + SUPPORT_LINK);
                getLogger().severe("═══════════════════════════════════════════════════");
            } else if (msg.contains("product not found")) {
                getLogger().severe("═══════════════════════════════════════════════════");
                getLogger().severe("LICENSE ERROR: PRODUCT NOT FOUND");
                getLogger().severe("This key isn't registered for PlotsLone.");
                getLogger().severe("Contact support: " + SUPPORT_LINK);
                getLogger().severe("═══════════════════════════════════════════════════");
            } else if (msg.contains("invalid")) {
                getLogger().severe("═══════════════════════════════════════════════════");
                getLogger().severe("INVALID LICENSE KEY");
                getLogger().severe("The key entered does not match any active license.");
                getLogger().severe("Double check your key or contact support: " + SUPPORT_LINK);
                getLogger().severe("═══════════════════════════════════════════════════");
            } else {
                getLogger().severe("═══════════════════════════════════════════════════");
                getLogger().severe("LICENSE CHECK FAILED");
                getLogger().severe("Reason: " + response.message);
                getLogger().severe("Need help? Join support: " + SUPPORT_LINK);
                getLogger().severe("═══════════════════════════════════════════════════");
            }
            return false;

        } catch (Exception e) {
            getLogger().severe("═══════════════════════════════════════════════════");
            getLogger().severe("LICENSE CHECK FAILED (Connection Error)");
            getLogger().severe("Error: " + e.getMessage());
            getLogger().severe("Join support if this keeps happening: " + SUPPORT_LINK);
            getLogger().severe("═══════════════════════════════════════════════════");
            return false;
        }
    }

    private static class LicenseResponse {
        boolean valid;
        String message;
        String expiration;
    }

    private boolean checkDependencies() {
        Plugin worldGuard = Bukkit.getPluginManager().getPlugin("WorldGuard");
        if (worldGuard != null && worldGuard.isEnabled()) {
            try {
                WorldGuard.getInstance().getPlatform().getRegionContainer();
                worldGuardEnabled = true;
            } catch (Exception e) {
                getLogger().severe("WorldGuard API initialization failed!");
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
        PluginManager pm = Bukkit.getPluginManager();
        pm.registerEvents(new SelectionListener(this), this);
        pm.registerEvents(new SignListener(this), this);
        pm.registerEvents(new PlayerJoinListener(this), this);
        pm.registerEvents(new RegionProtectionListener(this), this);
        pm.registerEvents(new MobGriefingListener(this), this);
        pm.registerEvents(new VaultListener(this), this);
    }

    private void startTasks() {
        int checkInterval = getConfig().getInt("time-check.check-interval", 1);
        new ExpirationTask(this).runTaskTimer(this, 20L * 60L, 20L * 60L * checkInterval);

        if (getConfig().getBoolean("sign.auto-update", true)) {
            new SignUpdateTask(this).runTaskTimer(this, 20L, 20L);
        }

        int saveInterval = getConfig().getInt("storage.save-interval", 5);
        Bukkit.getScheduler().runTaskTimer(this,
                () -> dataManager.saveData(),
                20L * 60L * saveInterval,
                20L * 60L * saveInterval);

        Bukkit.getScheduler().runTaskTimer(this,
                () -> {
                    if (!vaultIntegration.isEnabled()) {
                        vaultIntegration.recheckVault();
                        if (vaultIntegration.isEnabled()) {
                            getLogger().info("✔ Vault detected and successfully hooked over secondary task check!");
                        }
                    }
                },
                20L * 30L,
                20L * 30L);
    }

    public static PlotsLone getInstance()         { return instance; }
    public PlotManager getPlotManager()           { return plotManager; }
    public CurrencyManager getCurrencyManager()   { return currencyManager; }
    public SelectionManager getSelectionManager() { return selectionManager; }
    public BorderManager getBorderManager()       { return borderManager; }
    public DataManager getDataManager()           { return dataManager; }
    public MessageUtil getMessageUtil()           { return messageUtil; }
    public RatingManager getRatingManager()       { return ratingManager; }
    public VisitorTracker getVisitorTracker()     { return visitorTracker; }
    public VaultIntegration getVaultIntegration() { return vaultIntegration; }
    public boolean isWorldGuardEnabled()          { return worldGuardEnabled; }
    public boolean isWorldEditEnabled()           { return worldEditEnabled; }
}