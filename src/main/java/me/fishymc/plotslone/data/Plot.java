    package me.fishymc.plotslone.data;

    import org.bukkit.Location;
    import org.bukkit.Material;
    import org.bukkit.World;
    import org.bukkit.inventory.ItemStack;
    import me.fishymc.plotslone.utils.ItemStackSerializer;

    import java.util.*;

    public class Plot {
        private String plotId;
        private String worldName;
        private int minX, minY, minZ, maxX, maxY, maxZ;
        private UUID owner;
        private Set<UUID> members;
        private boolean pvpEnabled;
        private double price;
        private ItemStack currency;
        private long expirationTime;
        private Set<Location> signLocations;
        private Location homeLocation;
        private String creatorUUID;

        public Plot(String plotId, String worldName, int minX, int minZ, int maxX, int maxZ, String creatorUUID) {
            this(plotId, worldName, minX, Integer.MIN_VALUE, minZ, maxX, Integer.MAX_VALUE, maxZ, creatorUUID);
        }

        public Plot(String plotId, String worldName, int minX, int minY, int minZ, int maxX, int maxY, int maxZ, String creatorUUID) {
            this.plotId = plotId;
            this.worldName = worldName;
            this.minX = Math.min(minX, maxX);
            this.minY = Math.min(minY, maxY);
            this.minZ = Math.min(minZ, maxZ);
            this.maxX = Math.max(minX, maxX);
            this.maxY = Math.max(minY, maxY);
            this.maxZ = Math.max(minZ, maxZ);
            this.owner = null;
            this.members = new HashSet<>();
            this.pvpEnabled = false;
            this.price = -1;
            this.currency = null;
            this.expirationTime = -1;
            this.signLocations = new HashSet<>();
            this.homeLocation = null;
            this.creatorUUID = creatorUUID;
        }

        public boolean contains(Location loc) {
            if (!loc.getWorld().getName().equals(worldName)) return false;
            int x = loc.getBlockX();
            int y = loc.getBlockY();
            int z = loc.getBlockZ();
            return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
        }

        public boolean isOwner(UUID uuid) {
            return owner != null && owner.equals(uuid);
        }

        public boolean isMember(UUID uuid) {
            return members.contains(uuid);
        }

        public boolean hasAccess(UUID uuid) {
            return isOwner(uuid) || isMember(uuid);
        }

        public boolean isOwned() {
            return owner != null;
        }

        public boolean isPvpEnabled() {
            return pvpEnabled;
        }

        public void setPvpEnabled(boolean pvpEnabled) {
            this.pvpEnabled = pvpEnabled;
        }

        public boolean isExpired() {
            if (!isOwned() || expirationTime == -1) return false;
            return System.currentTimeMillis() >= expirationTime;
        }

        public long getTimeRemaining() {
            if (!isOwned() || expirationTime == -1) return 0;
            return Math.max(0, expirationTime - System.currentTimeMillis());
        }

        public boolean addMember(UUID uuid) {
            if (isOwner(uuid)) return false;
            return members.add(uuid);
        }

        public boolean removeMember(UUID uuid) {
            return members.remove(uuid);
        }

        public void clearMembers() {
            members.clear();
        }

        public void addTime(int hours) {
            long hoursInMillis = hours * 60L * 60L * 1000L;
            if (expirationTime == -1) {
                expirationTime = System.currentTimeMillis() + hoursInMillis;
            } else {
                expirationTime += hoursInMillis;
            }
        }

        public void setTime(int hours) {
            expirationTime = System.currentTimeMillis() + (hours * 60L * 60L * 1000L);
        }

        public void removeOwner() {
            this.owner = null;
            this.expirationTime = -1;
            clearMembers();
        }

        public void addSign(Location loc) {
            signLocations.add(loc);
        }

        public void removeSign(Location loc) {
            signLocations.remove(loc);
        }

        public Location getCenterLocation(World world) {
            int centerX = (minX + maxX) / 2;
            int centerZ = (minZ + maxZ) / 2;
            return new Location(world, centerX, world.getHighestBlockYAt(centerX, centerZ), centerZ);
        }

        public String getPlotId() {
            return plotId;
        }

        public String getWorldName() {
            return worldName;
        }

        public int getMinX() {
            return minX;
        }

        public int getMinZ() {
            return minZ;
        }

        public int getMinY() {
            return minY;
        }

        public int getMaxX() {
            return maxX;
        }

        public int getMaxY() {
            return maxY;
        }

        public int getMaxZ() {
            return maxZ;
        }

        public UUID getOwner() {
            return owner;
        }

        public void setOwner(UUID owner) {
            this.owner = owner;
        }

        public Set<UUID> getMembers() {
            return new HashSet<>(members);
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public ItemStack getCurrency() {
            return currency;
        }

        public void setCurrency(ItemStack currency) {
            this.currency = currency;
        }

        public long getExpirationTime() {
            return expirationTime;
        }

        public void setExpirationTime(long expirationTime) {
            this.expirationTime = expirationTime;
        }

        public Set<Location> getSignLocations() {
            return new HashSet<>(signLocations);
        }

        public Location getHomeLocation() {
            return homeLocation;
        }

        public void setHomeLocation(Location homeLocation) {
            this.homeLocation = homeLocation;
        }

        public String getCreatorUUID() {
            return creatorUUID;
        }

        public Map<String, Object> serialize() {
            Map<String, Object> data = new HashMap<>();
            data.put("plotId", plotId);
            data.put("worldName", worldName);
            data.put("minX", minX);
            data.put("minY", minY);
            data.put("minZ", minZ);
            data.put("maxX", maxX);
            data.put("maxY", maxY);
            data.put("maxZ", maxZ);
            data.put("owner", owner != null ? owner.toString() : null);
            data.put("pvpEnabled", pvpEnabled);

            List<String> memberList = new ArrayList<>();
            for (UUID member : members) {
                memberList.add(member.toString());
            }
            data.put("members", memberList);

            data.put("price", price);
            data.put("currency", ItemStackSerializer.toBase64(currency));
            data.put("expirationTime", expirationTime);

            List<Map<String, Object>> signs = new ArrayList<>();
            for (Location loc : signLocations) {
                Map<String, Object> signData = new HashMap<>();
                signData.put("world", loc.getWorld().getName());
                signData.put("x", loc.getBlockX());
                signData.put("y", loc.getBlockY());
                signData.put("z", loc.getBlockZ());
                signs.add(signData);
            }
            data.put("signs", signs);

            if (homeLocation != null) {
                Map<String, Object> homeData = new HashMap<>();
                homeData.put("world", homeLocation.getWorld().getName());
                homeData.put("x", homeLocation.getX());
                homeData.put("y", homeLocation.getY());
                homeData.put("z", homeLocation.getZ());
                homeData.put("yaw", homeLocation.getYaw());
                homeData.put("pitch", homeLocation.getPitch());
                data.put("home", homeData);
            }

            data.put("creatorUUID", creatorUUID);

            return data;
        }
        @SuppressWarnings("unchecked")
        public static Plot deserialize(Map<String, Object> data) {
            String plotId = (String) data.get("plotId");
            String worldName = (String) data.get("worldName");
            int minX = ((Number) data.get("minX")).intValue();
            int minY = data.get("minY") instanceof Number ? ((Number) data.get("minY")).intValue() : Integer.MIN_VALUE;
            int minZ = ((Number) data.get("minZ")).intValue();
            int maxX = ((Number) data.get("maxX")).intValue();
            int maxY = data.get("maxY") instanceof Number ? ((Number) data.get("maxY")).intValue() : Integer.MAX_VALUE;
            int maxZ = ((Number) data.get("maxZ")).intValue();
            String creatorUUID = (String) data.get("creatorUUID");

            Plot plot = new Plot(plotId, worldName, minX, minY, minZ, maxX, maxY, maxZ, creatorUUID);

            if (data.get("owner") != null) {
                plot.setOwner(UUID.fromString((String) data.get("owner")));
            }

            Object pvpEnabled = data.get("pvpEnabled");
            if (pvpEnabled instanceof Boolean) {
                plot.setPvpEnabled((Boolean) pvpEnabled);
            }

            if (data.get("members") != null) {
                List<String> memberList = (List<String>) data.get("members");
                for (String memberStr : memberList) {
                    plot.addMember(UUID.fromString(memberStr));
                }
            }

            plot.setPrice(((Number) data.get("price")).doubleValue());

            plot.setCurrency(ItemStackSerializer.fromStorage(data.get("currency")));

            plot.setExpirationTime(((Number) data.get("expirationTime")).longValue());

            if (data.get("signs") != null) {
                List<Map<String, Object>> signs = (List<Map<String, Object>>) data.get("signs");
                for (Map<String, Object> signData : signs) {
                    String world = (String) signData.get("world");
                    int x = ((Number) signData.get("x")).intValue();
                    int y = ((Number) signData.get("y")).intValue();
                    int z = ((Number) signData.get("z")).intValue();
                    org.bukkit.World bukkitWorld = org.bukkit.Bukkit.getWorld(world);
                    if (bukkitWorld != null) {
                        plot.addSign(new Location(bukkitWorld, x, y, z));
                    }
                }
            }

            if (data.get("home") != null) {
                Map<String, Object> homeData = (Map<String, Object>) data.get("home");
                String world = (String) homeData.get("world");
                double x = ((Number) homeData.get("x")).doubleValue();
                double y = ((Number) homeData.get("y")).doubleValue();
                double z = ((Number) homeData.get("z")).doubleValue();
                float yaw = ((Number) homeData.get("yaw")).floatValue();
                float pitch = ((Number) homeData.get("pitch")).floatValue();
                org.bukkit.World bukkitWorld = org.bukkit.Bukkit.getWorld(world);
                if (bukkitWorld != null) {
                    plot.setHomeLocation(new Location(bukkitWorld, x, y, z, yaw, pitch));
                }
            }

            return plot;
        }
    }
