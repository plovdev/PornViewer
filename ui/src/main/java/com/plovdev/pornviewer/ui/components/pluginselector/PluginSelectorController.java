package com.plovdev.pornviewer.ui.components.pluginselector;

import com.plovdev.pornviewer.core.models.adapter.PluginInfo;

import java.nio.file.Path;

public interface PluginSelectorController {
    void init();

    void onPluginImport(Path pluginPath, PluginSelectorItem old);

    void onAdapterSelected(PluginInfo info);
}