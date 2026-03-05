package com.apple.eawt;

import java.awt.Image;
import java.awt.PopupMenu;

/**
 * Stub for Apple EAWT Application when running on Java 9+ where com.apple.eawt was removed.
 * Provides no-op implementations so Processing (PApplet) can run on macOS with modern JDKs.
 */
public class Application {
    private static final Application INSTANCE = new Application();

    public static Application getApplication() {
        return INSTANCE;
    }

    public void setQuitHandler(QuitHandler quitHandler) {
        /* no-op stub */
    }

    public void setQuitStrategy(QuitStrategy strategy) {
        /* no-op stub */
    }

    public void setAboutHandler(AboutHandler aboutHandler) {
        /* no-op stub */
    }

    public void setPreferencesHandler(PreferencesHandler preferencesHandler) {
        /* no-op stub */
    }

    public void setOpenFileHandler(OpenFilesHandler openFileHandler) {
        /* no-op stub */
    }

    public void setOpenURIHandler(OpenURIHandler openURIHandler) {
        /* no-op stub */
    }

    public void addAppEventListener(AppEventListener listener) {
        /* no-op stub */
    }

    public void removeAppEventListener(AppEventListener listener) {
        /* no-op stub */
    }

    public void setDockIconImage(Image image) {
        /* no-op stub */
    }

    public Image getDockIconImage() {
        return null;
    }

    public void setDockIconBadge(String badge) {
        /* no-op stub */
    }

    public void setDefaultMenuBar(javax.swing.JMenuBar menuBar) {
        /* no-op stub */
    }

    public void setDockMenu(PopupMenu menu) {
        /* no-op stub */
    }

    public PopupMenu getDockMenu() {
        return null;
    }

    public void enableSuddenTermination() {
        /* no-op stub */
    }

    public void disableSuddenTermination() {
        /* no-op stub */
    }

    public void requestForeground(boolean allWindows) {
        /* no-op stub */
    }

    public void requestUserAttention(boolean critical) {
        /* no-op stub */
    }

    public void openHelpViewer() {
        /* no-op stub */
    }

    public enum QuitStrategy {
        SYSTEM_EXIT_0,
        CLOSE_ALL_WINDOWS
    }

    public interface AboutHandler {
        void handleAbout();
    }

    public interface PreferencesHandler {
        void handlePreferences();
    }

    public interface OpenFilesHandler {
        void openFiles(AppEvent.OpenFilesEvent e);
    }

    public interface OpenURIHandler {
        void openURI(AppEvent.OpenURIEvent e);
    }

    public interface AppEventListener {}
}
