package com.plovdev.pornviewer.pvvasupport.exceptions;

import com.plovdev.pornviewer.core.errorapi.ErrorNotify;
import com.plovdev.pornviewer.core.exceptions.PornViewerException;
import com.plovdev.pornviewer.pvvasupport.utils.PluginUtils;

public class PluginUnsupportedOperationException extends PornViewerException {
    private final String pluginId;

    public PluginUnsupportedOperationException(String message, String pid) {
        super(message);
        this.pluginId = pid;
    }

    public String getPluginId() {
        return pluginId;
    }

    @Override
    public ErrorNotify.ErrorType getErrorType() {
        if (PluginUtils.isDefaultPlugin(pluginId)) {
            return ErrorNotify.ErrorType.NONE;
        } else {
            return ErrorNotify.ErrorType.INFO;
        }
    }
}