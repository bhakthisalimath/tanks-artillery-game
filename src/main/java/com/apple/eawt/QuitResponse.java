package com.apple.eawt;

/**
 * Stub for Apple EAWT QuitResponse when running on Java 9+ where com.apple.eawt was removed.
 */
public interface QuitResponse {
    void performQuit();
    void cancelQuit();
}
