package me.fishymc.plotslone.utils;

public class TimeUtil {

    public static String formatTime(long milliseconds) {
        if (milliseconds <= 0) return "0m";

        long seconds = milliseconds / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (days > 0) {
            long remainingHours = hours % 24;
            if (remainingHours > 0) {
                return days + "d " + remainingHours + "h";
            }
            return days + "d";
        }

        if (hours > 0) {
            long remainingMinutes = minutes % 60;
            if (remainingMinutes > 0) {
                return hours + "h " + remainingMinutes + "m";
            }
            return hours + "h";
        }

        if (minutes > 0) {
            return minutes + "m";
        }

        return seconds + "s";
    }

    public static String formatTimeLong(long milliseconds) {
        if (milliseconds <= 0) return "0 minutes";

        long seconds = milliseconds / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        StringBuilder sb = new StringBuilder();

        if (days > 0) {
            sb.append(days).append(days == 1 ? " day" : " days");
            hours = hours % 24;
            if (hours > 0) {
                sb.append(", ").append(hours).append(hours == 1 ? " hour" : " hours");
            }
            return sb.toString();
        }

        if (hours > 0) {
            sb.append(hours).append(hours == 1 ? " hour" : " hours");
            minutes = minutes % 60;
            if (minutes > 0) {
                sb.append(", ").append(minutes).append(minutes == 1 ? " minute" : " minutes");
            }
            return sb.toString();
        }

        if (minutes > 0) {
            sb.append(minutes).append(minutes == 1 ? " minute" : " minutes");
            return sb.toString();
        }

        return seconds + (seconds == 1 ? " second" : " seconds");
    }
}