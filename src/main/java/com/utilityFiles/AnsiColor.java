package com.utilityFiles;

public enum AnsiColor {

    RESET("\u001B[0m"),

    SKY_BLUE("\u001B[38;2;135;206;235m"),
    PERIWINKLE("\u001B[38;2;180;190;254m"),
    LAVENDER("\u001B[38;2;203;166;247m"),
    ROSEWATER("\u001B[38;2;245;224;220m"),
    SAKURA_PINK("\u001B[38;2;245;194;231m"),
    CORAL_BLUSH("\u001B[38;2;243;139;168m"),
    PEACH_CREAM("\u001B[38;2;250;179;135m"),
    WARM_BUTTER("\u001B[38;2;249;226;175m"),
    SAGE_MINT("\u001B[38;2;166;227;161m"),
    SEAFOAM_TEAL("\u001B[38;2;148;226;213m"),
    SLATE_GRAY("\u001B[38;2;147;153;178m"),
    CLOUD_WHITE("\u001B[38;2;205;214;244m"),

    BLACK("\u001B[30m"),
    RED("\u001B[31m"),
    GREEN("\u001B[32m"),
    YELLOW("\u001B[33m"),
    BLUE("\u001B[34m"),
    PURPLE("\u001B[35m"),
    CYAN("\u001B[36m"),
    WHITE("\u001B[37m"),
    BRIGHT_BLACK("\u001B[90m"),
    BRIGHT_RED("\u001B[91m"),
    BRIGHT_GREEN("\u001B[92m"),
    BRIGHT_YELLOW("\u001B[93m"),
    BRIGHT_BLUE("\u001B[94m"),
    BRIGHT_PURPLE("\u001B[95m"),
    BRIGHT_CYAN("\u001B[96m"),
    BRIGHT_WHITE("\u001B[97m");

    private final String code;

    AnsiColor(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
