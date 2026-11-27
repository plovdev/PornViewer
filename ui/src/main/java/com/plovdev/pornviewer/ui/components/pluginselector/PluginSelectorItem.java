package com.plovdev.pornviewer.ui.components.pluginselector;

import com.plovdev.pornviewer.core.models.adapter.PluginInfo;

import java.util.Objects;

public sealed interface PluginSelectorItem {
    record PluginItem(PluginInfo info) implements PluginSelectorItem {
        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            PluginItem that = (PluginItem) o;
            return Objects.equals(info.systemPluginId(), that.info.systemPluginId());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(info.systemPluginId());
        }
    }

    record SeparatorItem() implements PluginSelectorItem {
    }

    record ImportAction() implements PluginSelectorItem {
    }
}