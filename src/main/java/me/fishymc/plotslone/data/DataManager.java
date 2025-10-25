package me.fishymc.plotslone.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import me.fishymc.plotslone.PlotsLone;
import me.fishymc.plotslone.managers.VisitorTracker;
import me.fishymc.plotslone.managers.RatingManager;
import org.bukkit.inventory.ItemStack;

import java.io.*;
import java.lang.reflect.Type;
import java.util.*;

public class DataManager {
    private final PlotsLone plugin;
    private final File dataFolder;
    private final File plotsFile;
    private final File currenciesFile;
    private final File visitorsFile;
    private final File ratingsFile;
    private final Gson gson;

    public DataManager(PlotsLone plugin) {
        this.plugin = plugin;
        this.dataFolder = plugin.getDataFolder();
        this.plotsFile = new File(dataFolder, "plots.json");
        this.currenciesFile = new File(dataFolder, "currencies.json");
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.visitorsFile = new File(dataFolder, "visitors.json");
        this.ratingsFile = new File(dataFolder, "ratings.json");

        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
    }
    public void loadData() {
        loadPlots();
        loadCurrencies();
    }
    public void saveData() {
        savePlots();
        saveCurrencies();
    }
    @SuppressWarnings("unchecked")
    private void loadPlots() {
        if (!plotsFile.exists()) {
            plugin.getLogger().info("No plots data file found, starting fresh.");
            return;
        }

        try (Reader reader = new FileReader(plotsFile)) {
            Type type = new TypeToken<List<Map<String, Object>>>(){}.getType();
            List<Map<String, Object>> plotDataList = gson.fromJson(reader, type);

            if (plotDataList == null) {
                plugin.getLogger().warning("Plots file is empty or invalid.");
                return;
            }

            int loaded = 0;
            for (Map<String, Object> plotData : plotDataList) {
                try {
                    Plot plot = Plot.deserialize(plotData);
                    plugin.getPlotManager().addPlot(plot);
                    loaded++;
                } catch (Exception e) {
                    plugin.getLogger().warning("Failed to load plot: " + e.getMessage());
                    e.printStackTrace();
                }
            }

            plugin.getLogger().info("Loaded " + loaded + " plots from storage.");

        } catch (IOException e) {
            plugin.getLogger().severe("Failed to load plots: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void savePlots() {
        try (Writer writer = new FileWriter(plotsFile)) {
            List<Map<String, Object>> plotDataList = new ArrayList<>();

            for (Plot plot : plugin.getPlotManager().getPlots()) {
                plotDataList.add(plot.serialize());
            }

            gson.toJson(plotDataList, writer);

        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save plots: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private void loadCurrencies() {
        if (!currenciesFile.exists()) {
            plugin.getLogger().info("No currencies data file found, starting fresh.");
            return;
        }

        try (Reader reader = new FileReader(currenciesFile)) {
            Type type = new TypeToken<Map<String, Map<String, Object>>>(){}.getType();
            Map<String, Map<String, Object>> currencyDataMap = gson.fromJson(reader, type);

            if (currencyDataMap == null) {
                plugin.getLogger().warning("Currencies file is empty or invalid.");
                return;
            }

            Map<UUID, ItemStack> currencies = new HashMap<>();

            for (Map.Entry<String, Map<String, Object>> entry : currencyDataMap.entrySet()) {
                try {
                    UUID uuid = UUID.fromString(entry.getKey());
                    ItemStack currency = ItemStack.deserialize(entry.getValue());
                    currencies.put(uuid, currency);
                } catch (Exception e) {
                    plugin.getLogger().warning("Failed to load currency for " + entry.getKey());
                }
            }

            plugin.getCurrencyManager().loadCurrencies(currencies);
            plugin.getLogger().info("Loaded " + currencies.size() + " admin currencies.");

        } catch (IOException e) {
            plugin.getLogger().severe("Failed to load currencies: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private void saveCurrencies() {
        try (Writer writer = new FileWriter(currenciesFile)) {
            Map<String, Map<String, Object>> currencyDataMap = new HashMap<>();

            for (Map.Entry<UUID, ItemStack> entry : plugin.getCurrencyManager().getAllCurrencies().entrySet()) {
                currencyDataMap.put(entry.getKey().toString(), entry.getValue().serialize());
            }

            gson.toJson(currencyDataMap, writer);

        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save currencies: " + e.getMessage());
            e.printStackTrace();
        }
    }
}