
package todo.v1.model;

public enum Priority {
    LOW,
    MEDIUM,
    HIGH;

    public static Priority fromInput(String value) {
        return switch (value.trim().toLowerCase()) {
            case "1", "low", "کم" -> LOW;
            case "2", "medium", "متوسط" -> MEDIUM;
            case "3", "high", "زیاد" -> HIGH;
            default -> throw new IllegalArgumentException(
                    "اولویت باید کم، متوسط یا زیاد باشد."
            );
        };
    }
}
