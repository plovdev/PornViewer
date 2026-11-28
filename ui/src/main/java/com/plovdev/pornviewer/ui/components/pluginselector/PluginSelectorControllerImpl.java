package com.plovdev.pornviewer.ui.components.pluginselector;

import com.plovdev.pornviewer.core.events.GlobalEventManager;
import com.plovdev.pornviewer.core.models.adapter.PluginInfo;
import com.plovdev.pornviewer.core.utils.Globals;
import com.plovdev.pornviewer.database.tables.PluginsProvider;
import com.plovdev.pornviewer.pvvasupport.loading.PVVALoaderManager;
import com.plovdev.pornviewer.pvvasupport.utils.PluginUtils;
import com.plovdev.pornviewer.settings.SettingsManager;
import com.plovdev.pornviewer.ui.events.PluginAdapterChanged;
import org.plovdev.pvva.models.PVVAHost;

import java.nio.file.Path;

public class PluginSelectorControllerImpl implements PluginSelectorController {
    private static final SettingsManager manager = SettingsManager.getInstance();

    private final PluginSelectorCombobox combobox;

    public PluginSelectorControllerImpl(PluginSelectorCombobox combobox) {
        this.combobox = combobox;
    }

    @Override
    public void init() {
        PluginInfo settingsInfo = null;

        for (PluginInfo info : PluginsProvider.getAllAdapters()) {
            if (!PluginUtils.isDefaultPlugin(info.systemPluginId())) {
                combobox.addItem(info);
                if (info.systemPluginId().equals(manager.getAppSettings().getAdapter())) {
                    settingsInfo = info;
                }
            }
        }

        if (settingsInfo != null) {
            combobox.select(new PluginSelectorItem.PluginItem(settingsInfo));
        }
    }

    @Override
    public void onPluginImport(Path pluginPath, PluginSelectorItem old) {
        Globals.executeVirtual(() -> {
            try {
                PVVAHost host = PVVALoaderManager.importPlugin(pluginPath);
                PluginInfo info = PluginUtils.toInfo(host);
                PluginSelectorItem selectorItem = new PluginSelectorItem.PluginItem(info);

                combobox.addAndSelectFirst(selectorItem);
            } catch (Exception e) {
                combobox.select(old);
                throw e;
            } finally {
                combobox.enable();
            }
        });
    }

    @Override
    public void onAdapterSelected(PluginInfo info) {
        if (info == null) {
            return;
        }

        String newAdapterId = info.systemPluginId();
        String currentAdapterId = manager.getAppSettings().getAdapter();

        if (newAdapterId.equals(currentAdapterId)) {
            return;
        }

        manager.getAppSettings().setAdapter(newAdapterId);
        GlobalEventManager.broadcastEvent(new PluginAdapterChanged(newAdapterId));
    }
}