package com.nayepankh.vims.client.util;

import com.nayepankh.vims.client.api.ApiException;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import java.awt.Component;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Runs a blocking API call off the Event Dispatch Thread and delivers the
 * result (or a friendly error dialog) back on the EDT.
 */
public final class SwingAsync {

    private SwingAsync() {
    }

    public static <T> void run(Component owner, Callable<T> task, Consumer<T> onSuccess) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ee) {
                    showError(owner, ee.getCause() != null ? ee.getCause() : ee);
                }
            }
        }.execute();
    }

    public static void showError(Component owner, Throwable t) {
        if (t instanceof ApiException api && api.hasFieldErrors()) {
            StringBuilder sb = new StringBuilder(api.getMessage()).append('\n');
            for (Map.Entry<String, String> e : api.getError().fieldErrors.entrySet()) {
                sb.append("\n• ").append(e.getKey()).append(": ").append(e.getValue());
            }
            JOptionPane.showMessageDialog(owner, sb.toString(),
                    "Validation error", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(owner, t.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
