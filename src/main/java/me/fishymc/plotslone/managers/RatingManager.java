package me.fishymc.plotslone.managers;

import me.fishymc.plotslone.PlotsLone;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

public class RatingManager {
    private final PlotsLone plugin;
    private final Map<String, PlotRatingData> plotRatings;

    public RatingManager(PlotsLone plugin) {
        this.plugin = plugin;
        this.plotRatings = new HashMap<>();
    }

    // Added this rating system in 1.2.0 :O
    public boolean ratePlot(String plotId, Player player, int rating) {
        if (rating < 1 || rating > 5) {
            return false;
        }

        PlotRatingData data = plotRatings.computeIfAbsent(plotId.toLowerCase(), k -> new PlotRatingData());
        data.addRating(player.getUniqueId(), player.getName(), rating);
        return true;
    }
    public boolean hasRated(String plotId, UUID playerUuid) {
        PlotRatingData data = plotRatings.get(plotId.toLowerCase());
        return data != null && data.hasRated(playerUuid);
    }
    public int getPlayerRating(String plotId, UUID playerUuid) {
        PlotRatingData data = plotRatings.get(plotId.toLowerCase());
        return data != null ? data.getPlayerRating(playerUuid) : 0;
    }
    public double getAverageRating(String plotId) {
        PlotRatingData data = plotRatings.get(plotId.toLowerCase());
        return data != null ? data.getAverageRating() : 0.0;
    }
    public int getRatingCount(String plotId) {
        PlotRatingData data = plotRatings.get(plotId.toLowerCase());
        return data != null ? data.getRatingCount() : 0;
    }
    public String getStarDisplay(String plotId) {
        double avg = getAverageRating(plotId);
        int fullStars = (int) Math.round(avg);
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            if (i < fullStars) {
                stars.append("⭐");
            } else {
                stars.append("☆");
            }
        }
        return stars.toString();
    }
    public List<Map.Entry<String, PlotRatingData>> getTopRatedPlots(int limit) {
        return plotRatings.entrySet().stream()
                .filter(entry -> entry.getValue().getRatingCount() >= 3)
                .sorted((e1, e2) -> Double.compare(e2.getValue().getAverageRating(), e1.getValue().getAverageRating()))
                .limit(limit)
                .collect(Collectors.toList());
    }
    public void loadData(Map<String, PlotRatingData> data) {
        plotRatings.clear();
        plotRatings.putAll(data);
    }
    public Map<String, PlotRatingData> getAllData() {
        return new HashMap<>(plotRatings);
    }
    public void clearPlotRatings(String plotId) {
        plotRatings.remove(plotId.toLowerCase());
    }
    public static class PlotRatingData {
        private final Map<UUID, PlayerRating> ratings;
        private double averageRating;

        public PlotRatingData() {
            this.ratings = new HashMap<>();
            this.averageRating = 0.0;
        }

        public void addRating(UUID uuid, String name, int rating) {
            ratings.put(uuid, new PlayerRating(name, rating, System.currentTimeMillis()));
            calculateAverage();
        }

        public boolean hasRated(UUID uuid) {
            return ratings.containsKey(uuid);
        }

        public int getPlayerRating(UUID uuid) {
            PlayerRating rating = ratings.get(uuid);
            return rating != null ? rating.getRating() : 0;
        }

        public int getRatingCount() {
            return ratings.size();
        }

        public double getAverageRating() {
            return averageRating;
        }

        private void calculateAverage() {
            if (ratings.isEmpty()) {
                averageRating = 0.0;
                return;
            }

            int sum = ratings.values().stream().mapToInt(PlayerRating::getRating).sum();
            averageRating = (double) sum / ratings.size();
        }

        public Map<String, Object> serialize() {
            Map<String, Object> data = new HashMap<>();

            Map<String, Map<String, Object>> ratingsMap = new HashMap<>();
            for (Map.Entry<UUID, PlayerRating> entry : ratings.entrySet()) {
                ratingsMap.put(entry.getKey().toString(), entry.getValue().serialize());
            }
            data.put("ratings", ratingsMap);
            data.put("averageRating", averageRating);

            return data;
        }

        @SuppressWarnings("unchecked")
        public static PlotRatingData deserialize(Map<String, Object> data) {
            PlotRatingData ratingData = new PlotRatingData();

            Map<String, Map<String, Object>> ratingsMap = (Map<String, Map<String, Object>>) data.get("ratings");
            if (ratingsMap != null) {
                for (Map.Entry<String, Map<String, Object>> entry : ratingsMap.entrySet()) {
                    UUID uuid = UUID.fromString(entry.getKey());
                    PlayerRating rating = PlayerRating.deserialize(entry.getValue());
                    ratingData.ratings.put(uuid, rating);
                }
            }

            if (data.containsKey("averageRating")) {
                ratingData.averageRating = ((Number) data.get("averageRating")).doubleValue();
            } else {
                ratingData.calculateAverage();
            }

            return ratingData;
        }
    }
    public static class PlayerRating {
        private final String playerName;
        private final int rating;
        private final long timestamp;

        public PlayerRating(String playerName, int rating, long timestamp) {
            this.playerName = playerName;
            this.rating = rating;
            this.timestamp = timestamp;
        }

        public String getPlayerName() {
            return playerName;
        }

        public int getRating() {
            return rating;
        }

        public long getTimestamp() {
            return timestamp;
        }

        public Map<String, Object> serialize() {
            Map<String, Object> data = new HashMap<>();
            data.put("playerName", playerName);
            data.put("rating", rating);
            data.put("timestamp", timestamp);
            return data;
        }

        public static PlayerRating deserialize(Map<String, Object> data) {
            String playerName = (String) data.get("playerName");
            int rating = ((Number) data.get("rating")).intValue();
            long timestamp = ((Number) data.get("timestamp")).longValue();
            return new PlayerRating(playerName, rating, timestamp);
        }
    }
}