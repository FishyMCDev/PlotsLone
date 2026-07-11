package me.fishymc.plotslone.managers;

import org.bukkit.plugin.java.JavaPlugin;
import com.google.gson.Gson;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class LicenseManager {

    private static final String PRODUCT_NAME = "PlotsLone";
    private static final String BASE_URL = "https://studio.literaluu.xyz/api/license/verify";

    private final JavaPlugin plugin;
    private final Gson gson = new Gson();

    private String lastMessage = "Unknown error";

    public LicenseManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean verifyLicense() {
        String key = plugin.getConfig().getString("license-key", "");

        if (key == null || key.isBlank() || key.equals("PUT-YOUR-KEY-HERE")) {
            lastMessage = "No license key set in config.yml.";
            return false;
        }

        try {
            String url = BASE_URL
                    + "?key=" + URLEncoder.encode(key, StandardCharsets.UTF_8)
                    + "&product=" + URLEncoder.encode(PRODUCT_NAME, StandardCharsets.UTF_8);

            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            int status = conn.getResponseCode();
            if (status != 200) {
                lastMessage = "License server returned HTTP " + status;
                return false;
            }

            LicenseResponse response;
            try (InputStreamReader reader = new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)) {
                response = gson.fromJson(reader, LicenseResponse.class);
            }

            if (response == null) {
                lastMessage = "Empty response from license server.";
                return false;
            }

            lastMessage = response.message != null ? response.message : "No message provided.";
            return response.valid;

        } catch (Exception e) {
            lastMessage = "License check failed: " + e.getMessage();
            return false;
        }
    }

    public String getLastMessage() {
        return lastMessage;
    }

    private static class LicenseResponse {
        boolean valid;
        String message;
        String expiration;
    }
}