package com.plovdev.pornviewer.ui.components;

import com.plovdev.pornviewer.ui.events.ParseCommand;
import javafx.scene.control.Tab;

public class PornTab extends Tab {
    private boolean isDirty = true;
    private ParseCommand.TabType tabType;

    public PornTab() {
        init();
    }

    public PornTab(String name) {
        super(name);
        init();
    }

    private void init() {
        this.setClosable(false);
        this.getStyleClass().add("porn-tab");
    }

    public ParseCommand.TabType getTabType() {
        return tabType;
    }

    public void setTabType(ParseCommand.TabType tabType) {
        this.tabType = tabType;
    }

    public boolean isDirty() {
        return isDirty;
    }

    public void setDirty(boolean dirty) {
        isDirty = dirty;
    }
}