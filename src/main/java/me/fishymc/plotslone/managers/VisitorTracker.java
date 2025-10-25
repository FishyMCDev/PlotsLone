//added in 1.2.0 :OOOO

package me.fishymc.plotslone.managers;

import me.fishymc.plotslone.PlotsLone;
import org.bukkit.entity.Player;

import java.util.*;

public class VisitorTracker {
    private final PlotsLone plugin;
    private final Map<String, PlotVisitorData> plotVisitors;

    public VisitorTracker(PlotsLone plugin) {
        this.plugin = plugin;
        this.plotVisitors = new HashMap<>();
    }

    public void logVisit(String plotId, Player player) {
        PlotVisitorData data = plotVisitors.computeIfAbsent(plotId.toLowerCase(), k -> new PlotVisitorData());
        data.addVisit(player.getUniqueId(), player.getName());
    }
    public PlotVisitorData getVisitorData(String plotId) {
        return plotVisitors.getOrDefault(plotId.toLowerCase(), new PlotVisitorData());
    }
    public int getTotalVisits(String plotId) {
        PlotVisitorData data = plotVisitors.get(plotId.toLowerCase());
        return data != null ? data.getTotalVisits() : 0;
    }
    public int getUniqueVisitors(String plotId) {
        PlotVisitorData data = plotVisitors.get(plotId.toLowerCase());
        return data != null ? data.getUniqueVisitors() : 0;
    }
    public List<VisitorEntry> getRecentVisitors(String plotId) {
        PlotVisitorData data = plotVisitors.get(plotId.toLowerCase());
        return data != null ? data.getRecentVisitors(10) : new ArrayList<>();
    }
    public void loadData(Map<String, PlotVisitorData> data) {
        plotVisitors.clear();
        plotVisitors.putAll(data);
    }
    public Map<String, PlotVisitorData> getAllData() {
        return new HashMap<>(plotVisitors);
    }
    public void clearPlotData(String plotId) {
        plotVisitors.remove(plotId.toLowerCase());
    }

    public static class PlotVisitorData {
        private int totalVisits;
        private final Map<UUID, String> uniqueVisitors;
        private final List<VisitorEntry> recentVisits;

        public PlotVisitorData() {
            this.totalVisits = 0;
            this.uniqueVisitors = new HashMap<>();
            this.recentVisits = new ArrayList<>();
        }

        public void addVisit(UUID uuid, String name) {
            totalVisits++;
            uniqueVisitors.put(uuid, name);
            VisitorEntry entry = new VisitorEntry(uuid, name, System.currentTimeMillis());
            recentVisits.add(0, entry);
            if (recentVisits.size() > 50) {
                recentVisits.remove(recentVisits.size() - 1);
            }
        }

        public int getTotalVisits() {
            return totalVisits;
        }

        public int getUniqueVisitors() {
            return uniqueVisitors.size();
        }

        public List<VisitorEntry> getRecentVisitors(int count) {
            int limit = Math.min(count, recentVisits.size());
            return new ArrayList<>(recentVisits.subList(0, limit));
        }

        public Map<String, Object> serialize() {
            Map<String, Object> data = new HashMap<>();
            data.put("totalVisits", totalVisits);

            Map<String, String> visitorMap = new HashMap<>();
            for (Map.Entry<UUID, String> entry : uniqueVisitors.entrySet()) {
                visitorMap.put(entry.getKey().toString(), entry.getValue());
            }
            data.put("uniqueVisitors", visitorMap);

            List<Map<String, Object>> visitsList = new ArrayList<>();
            for (VisitorEntry entry : recentVisits) {
                visitsList.add(entry.serialize());
            }
            data.put("recentVisits", visitsList);

            return data;
        }

        @SuppressWarnings("unchecked")
        public static PlotVisitorData deserialize(Map<String, Object> data) {
            PlotVisitorData visitorData = new PlotVisitorData();
            visitorData.totalVisits = ((Number) data.get("totalVisits")).intValue();

            Map<String, String> visitorMap = (Map<String, String>) data.get("uniqueVisitors");
            if (visitorMap != null) {
                for (Map.Entry<String, String> entry : visitorMap.entrySet()) {
                    visitorData.uniqueVisitors.put(UUID.fromString(entry.getKey()), entry.getValue());
                }
            }

            List<Map<String, Object>> visitsList = (List<Map<String, Object>>) data.get("recentVisits");
            if (visitsList != null) {
                for (Map<String, Object> visitData : visitsList) {
                    visitorData.recentVisits.add(VisitorEntry.deserialize(visitData));
                }
            }

            return visitorData;
        }
    }
    public static class VisitorEntry {
        private final UUID uuid;
        private final String name;
        private final long timestamp;

        public VisitorEntry(UUID uuid, String name, long timestamp) {
            this.uuid = uuid;
            this.name = name;
            this.timestamp = timestamp;
        }

        public UUID getUuid() {
            return uuid;
        }

        public String getName() {
            return name;
        }

        public long getTimestamp() {
            return timestamp;
        }

        public String getTimeAgo() {
            long diff = System.currentTimeMillis() - timestamp;
            long seconds = diff / 1000;
            long minutes = seconds / 60;
            long hours = minutes / 60;
            long days = hours / 24;

            if (days > 0) return days + " day" + (days == 1 ? "" : "s") + " ago";
            if (hours > 0) return hours + " hour" + (hours == 1 ? "" : "s") + " ago";
            if (minutes > 0) return minutes + " minute" + (minutes == 1 ? "" : "s") + " ago";
            return "just now";
        }

        public Map<String, Object> serialize() {
            Map<String, Object> data = new HashMap<>();
            data.put("uuid", uuid.toString());
            data.put("name", name);
            data.put("timestamp", timestamp);
            return data;
        }

        public static VisitorEntry deserialize(Map<String, Object> data) {
            UUID uuid = UUID.fromString((String) data.get("uuid"));
            String name = (String) data.get("name");
            long timestamp = ((Number) data.get("timestamp")).longValue();
            return new VisitorEntry(uuid, name, timestamp);
        }
    }
}