package com.plovdev.pornviewer.pvvasupport.utils;

import com.plovdev.pornviewer.core.models.adapter.PluginInfo;
import com.plovdev.pornviewer.database.tables.PluginsProvider;
import com.plovdev.pornviewer.services.crypto.HexUtils;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.plovdev.pvva.models.PVVAHeader;
import org.plovdev.pvva.models.PVVAHost;
import org.plovdev.pvva.models.PluginJson;

public final class PluginUtils {
    private PluginUtils() {
    }

    public static boolean isDefaultPlugin(String pluginId) {
        return PluginsProvider.DEFAULT_SYSTEM_PLUGIN_ID.equals(pluginId);
    }

    @Contract("_ -> new")
    public static @NonNull PluginInfo toInfo(@NonNull PVVAHost host) {
        PVVAHeader header = host.header();
        PluginJson json = host.pluginJson();

        return new PluginInfo(header.getPluginId(), HexUtils.ofHex(header.getSystemPluginId()), json.developerId(), json.title(), json.version(), json.description(), json.author(), json.authorPage().orElse(null), json.licenseUrl().orElse(null), json.homepage().orElse(null), null, header.getMinAppVersion(), header.getMaxAppVersion(), header.getBuildId());
    }
}