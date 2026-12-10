package com.plovdev.pornviewer.core.errorapi.handlers;

import com.plovdev.pornviewer.core.errorapi.ErrorNotify;
import com.plovdev.pornviewer.core.errorapi.ExceptionContext;
import com.plovdev.pornviewer.core.errorapi.ExceptionHandler;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;

public class DialogExceptionHandler implements ExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(DialogExceptionHandler.class);

    @Override
    public List<ErrorNotify.ErrorType> supportedErrorTypes() {
        return List.of(ErrorNotify.ErrorType.ERROR, ErrorNotify.ErrorType.FATAL);
    }

    @Override
    public void handle(@NonNull ErrorNotify notify, ExceptionContext context) {
        if (GraphicsEnvironment.isHeadless()) {
            exit(notify);
            return;
        }

        Runnable showDialog = showDialogRunnable(notify, context);
        try {
            if (SwingUtilities.isEventDispatchThread()) {
                showDialog.run();
            } else {
                SwingUtilities.invokeLater(showDialog);
            }
        } catch (Exception e) {
            System.err.println("Error show dialog: " + e.getMessage());
            exit(notify);
        }
    }

    @Contract(pure = true)
    private @NonNull Runnable showDialogRunnable(ErrorNotify notify, ExceptionContext context) {
        return () -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception _) {
            }

            JPanel panel = new JPanel(new BorderLayout(0, 12));
            panel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
            panel.add(formHeaderLabel(notify, context), BorderLayout.NORTH);

            if (notify.error() != null) {
                JTextArea detailsArea = new JTextArea(formatStackTrace(notify.error()), 12, 56);
                detailsArea.setEditable(false);
                detailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
                detailsArea.setCaretPosition(0);

                JScrollPane scrollPane = new JScrollPane(detailsArea);
                scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
                panel.add(scrollPane, BorderLayout.CENTER);
            }

            Icon errorIcon = loadErrorIcon();

            try {
                String error = notify.type() == ErrorNotify.ErrorType.FATAL ? "Critical Error" : "Error";
                JOptionPane.showMessageDialog(null, panel, "PornViewer — " + error, JOptionPane.ERROR_MESSAGE, errorIcon);
            } catch (Exception e) {
                log.error("Error to show message: ", e);
            }

            exit(notify);
        };
    }

    @Contract("_, _ -> new")
    private @NonNull JLabel formHeaderLabel(@NonNull ErrorNotify notify, @NonNull ExceptionContext context) {
        String moduleName = context.callerModuleName() != null ? context.callerModuleName() : "unknown";
        long usedMb = context.usedMemoryBytes() / (1024 * 1024);
        long maxMb = context.maxMemoryBytes() / (1024 * 1024);

        return new JLabel(String.format(
                "<html><body style='width: 420px;'>" +
                        "<b style='font-size: 12px;'>%s</b><br><br>" +
                        "<span style='color: #555555; font-size: 10px;'>" +
                        "Module: <b>%s</b> &nbsp;|&nbsp; Thread: <b>%s</b> &nbsp;|&nbsp; RAM: <b>%d / %d MB</b>" +
                        "</span></body></html>",
                notify.message(),
                moduleName,
                context.threadName(),
                usedMb,
                maxMb
        ));
    }

    private Icon loadErrorIcon() {
        var url = getClass().getResource("/error.png");
        if (url != null) {
            return new ImageIcon(url);
        }
        return UIManager.getIcon("OptionPane.errorIcon");
    }

    private String formatStackTrace(@NonNull Throwable error) {
        StringWriter sw = new StringWriter();
        error.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }

    private void exit(@NonNull ErrorNotify notify) {
        if (notify.type() == ErrorNotify.ErrorType.FATAL) {
            System.exit(1);
        }
    }
}