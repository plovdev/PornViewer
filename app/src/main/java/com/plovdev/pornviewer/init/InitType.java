package com.plovdev.pornviewer.init;

public enum InitType {
    START("Launching PornViewer...", "start"),
    INIT_FILES("Preparing files map...", "files"),
    INIT_SECURITY("Initializing security...", "security"),
    INIT_SETTINGS("Loading settings...", "settings"),
    INIT_DATABASE("Initializing databases...", "database"),
    INIT_SERVER("Preparing server...", "server"),
    INIT_COMMON("Final initializating...", "common"),
    ERROR("Initializing error, check logs", "error"),
    FINISH("Finish", "finish");

    private final String message;
    private final String name;

    InitType(String message, String name) {
        this.message = message;
        this.name = name;
    }

    public String getMessage() {
        return message;
    }

    public String getName() {
        return name;
    }
}