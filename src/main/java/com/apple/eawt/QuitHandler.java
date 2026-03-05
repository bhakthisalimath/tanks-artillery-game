package com.apple.eawt;

/**
 * Stub for Apple EAWT QuitHandler when running on Java 9+ where com.apple.eawt was removed.
 * Allows Processing (PApplet) to load on macOS with modern JDKs.
 */
public interface QuitHandler {
    void handleQuitRequestWith(AppEvent.QuitEvent e, QuitResponse response);
}
