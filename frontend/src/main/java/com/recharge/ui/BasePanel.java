package com.recharge.ui;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** ABSTRACT CLASS: common code for every screen. Each screen must build its own UI. */
public abstract class BasePanel extends JPanel {

    protected abstract void buildUI();

    protected void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    protected void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    /** SwingWorker wraps exceptions, so this digs out the real message. */
    protected String messageOf(Exception e) {
        Throwable t = (e.getCause() != null) ? e.getCause() : e;
        return t.getMessage();
    }
}
