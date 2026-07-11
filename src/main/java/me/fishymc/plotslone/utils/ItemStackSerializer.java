package me.fishymc.plotslone.utils;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Map;

public final class ItemStackSerializer {
    private ItemStackSerializer() {
    }

    public static String toBase64(ItemStack item) {
        if (item == null) return null;

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream)) {
            dataOutput.writeObject(item);
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (Exception e) {
            throw new IllegalStateException("Could not serialize item stack", e);
        }
    }
    public static ItemStack fromStorage(Object data) {
        if (data == null) return null;

        if (data instanceof String) {
            try (ByteArrayInputStream inputStream = new ByteArrayInputStream(Base64.getDecoder().decode((String) data));
                 BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream)) {
                return (ItemStack) dataInput.readObject();
            } catch (Exception e) {
                throw new IllegalStateException("Could not deserialize item stack", e);
            }
        }

        if (data instanceof Map) {
            return ItemStack.deserialize((Map<String, Object>) data);
        }

        throw new IllegalArgumentException("Unsupported item stack storage type: " + data.getClass().getName());
    }
}
