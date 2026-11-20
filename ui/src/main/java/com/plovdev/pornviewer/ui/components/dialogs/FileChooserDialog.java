package com.plovdev.pornviewer.ui.components.dialogs;

import com.plovdev.pornviewer.services.files.PVFileManager;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;

public class FileChooserDialog {
    private final FileChooser chooser;
    private final Window stage;

    public FileChooserDialog(Window stage) {
        this(stage, "Open File", PVFileManager.getPVBasePath().toString());
    }

    public FileChooserDialog(Window stage, String title, FileChooser.ExtensionFilter... filters) {
        this(stage, title, PVFileManager.getPVBasePath().toString(), filters);
    }

    public FileChooserDialog(Window stage, String title, String dir, FileChooser.ExtensionFilter... filters) {
        this.chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().addAll(filters);
        chooser.setInitialDirectory(new File(dir));
        this.stage = stage;
    }

    public File openFile() {
        return chooser.showOpenDialog(stage);
    }

    public static File selectPvva(Window stage) {
        return new FileChooserDialog(stage, "Select PVVA", new FileChooser.ExtensionFilter("Video adapters", "*.pvva")).openFile();
    }
}