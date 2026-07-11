package me.fishymc.plotslone.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import me.fishymc.plotslone.PlotsLone;
import me.fishymc.plotslone.utils.ItemStackSerializer;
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
        loadVisitors();
        loadRatings();
    }

    public void saveData() {
        savePlots();
        saveCurrencies();
        saveVisitors();
        saveRatings();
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
            Type type = new TypeToken<Map<String, Object>>(){}.getType();
            Map<String, Object> currencyDataMap = gson.fromJson(reader, type);

            if (currencyDataMap == null) {
                plugin.getLogger().warning("Currencies file is empty or invalid.");
                return;
            }

            Map<UUID, ItemStack> currencies = new HashMap<>();

            for (Map.Entry<String, Object> entry : currencyDataMap.entrySet()) {
                try {
                    UUID uuid = UUID.fromString(entry.getKey());
                    ItemStack currency = ItemStackSerializer.fromStorage(entry.getValue());
                    currencies.put(uuid, currency);
                } catch (Exception e) {
                    plugin.getLogger().warning("Failed to load currency for " + entry.getKey() + ": " + e.getMessage());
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
            Map<String, String> currencyDataMap = new HashMap<>();

            for (Map.Entry<UUID, ItemStack> entry : plugin.getCurrencyManager().getAllCurrencies().entrySet()) {
                currencyDataMap.put(entry.getKey().toString(), ItemStackSerializer.toBase64(entry.getValue()));
            }

            gson.toJson(currencyDataMap, writer);

        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save currencies: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private void loadVisitors() {
        if (!visitorsFile.exists()) {
            plugin.getLogger().info("No visitors data file found, starting fresh.");
            return;
        }

        try (Reader reader = new FileReader(visitorsFile)) {
            Type type = new TypeToken<Map<String, Map<String, Object>>>(){}.getType();
            Map<String, Map<String, Object>> visitorDataMap = gson.fromJson(reader, type);

            if (visitorDataMap == null) {
                plugin.getLogger().warning("Visitors file is empty or invalid.");
                return;
            }

            Map<String, me.fishymc.plotslone.managers.VisitorTracker.PlotVisitorData> visitors = new HashMap<>();
            for (Map.Entry<String, Map<String, Object>> entry : visitorDataMap.entrySet()) {
                visitors.put(entry.getKey().toLowerCase(), me.fishymc.plotslone.managers.VisitorTracker.PlotVisitorData.deserialize(entry.getValue()));
            }

            plugin.getVisitorTracker().loadData(visitors);
            plugin.getLogger().info("Loaded visitor data for " + visitors.size() + " plots.");
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to load visitors: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void saveVisitors() {
        try (Writer writer = new FileWriter(visitorsFile)) {
            Map<String, Map<String, Object>> visitorDataMap = new HashMap<>();

            for (Map.Entry<String, me.fishymc.plotslone.managers.VisitorTracker.PlotVisitorData> entry : plugin.getVisitorTracker().getAllData().entrySet()) {
                visitorDataMap.put(entry.getKey(), entry.getValue().serialize());
            }

            gson.toJson(visitorDataMap, writer);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save visitors: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadRatings() {
        if (!ratingsFile.exists()) {
            plugin.getLogger().info("No ratings data file found, starting fresh.");
            return;
        }

        try (Reader reader = new FileReader(ratingsFile)) {
            Type type = new TypeToken<Map<String, Map<String, Object>>>(){}.getType();
            Map<String, Map<String, Object>> ratingDataMap = gson.fromJson(reader, type);

            if (ratingDataMap == null) {
                plugin.getLogger().warning("Ratings file is empty or invalid.");
                return;
            }

            Map<String, me.fishymc.plotslone.managers.RatingManager.PlotRatingData> ratings = new HashMap<>();
            for (Map.Entry<String, Map<String, Object>> entry : ratingDataMap.entrySet()) {
                ratings.put(entry.getKey().toLowerCase(), me.fishymc.plotslone.managers.RatingManager.PlotRatingData.deserialize(entry.getValue()));
            }

            plugin.getRatingManager().loadData(ratings);
            plugin.getLogger().info("Loaded rating data for " + ratings.size() + " plots.");
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to load ratings: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void saveRatings() {
        try (Writer writer = new FileWriter(ratingsFile)) {
            Map<String, Map<String, Object>> ratingDataMap = new HashMap<>();

            for (Map.Entry<String, me.fishymc.plotslone.managers.RatingManager.PlotRatingData> entry : plugin.getRatingManager().getAllData().entrySet()) {
                ratingDataMap.put(entry.getKey().toLowerCase(), entry.getValue().serialize());
            }

            gson.toJson(ratingDataMap, writer);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save ratings: " + e.getMessage());
            e.printStackTrace();
        }
    }
}