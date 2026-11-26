package ru.greendrop.lead;

public final class PhoneFormat {
    private PhoneFormat() { }

    /** Приводит номер к виду +79362658295. Если это не похоже на телефон, возвращает null. */
    public static String normalize(String raw) {
        if (raw == null || !raw.matches("[+\\d\\s()\\-.]+")) return null;
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() == 11 && digits.startsWith("8")) digits = "7" + digits.substring(1);
        if (digits.length() == 10 && digits.startsWith("9")) digits = "7" + digits;
        if (digits.length() == 11 && digits.startsWith("7")) return "+" + digits;
        boolean international = raw.trim().startsWith("+") && digits.length() >= 10 && digits.length() <= 15;
        return international ? "+" + digits : null;
    }

    /** +79362658295 -> +7 936 265-82-95 */
    public static String display(String normalized) {
        if (normalized.length() == 12 && normalized.startsWith("+7")) {
            return "+7 " + normalized.substring(2, 5) + " " + normalized.substring(5, 8) + "-"
                    + normalized.substring(8, 10) + "-" + normalized.substring(10);
        }
        return normalized;
    }
}
