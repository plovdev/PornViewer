package com.plovdev.pornviewer.ui.alerts;

public record Toast(String text, String styleClass, boolean playAnim, int animDelay, int toastTime) {
    public Toast(String text) {
        this(text, "alert", true, 300, 2000);
    }

    public Toast(String text, String styleClass) {
        this(text, styleClass, true, 300, 2000);
    }
}