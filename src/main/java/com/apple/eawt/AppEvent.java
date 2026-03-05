package com.apple.eawt;

import java.io.File;
import java.net.URI;
import java.util.List;

/**
 * Stub for Apple EAWT AppEvent when running on Java 9+ where com.apple.eawt was removed.
 */
public class AppEvent {
    public static class QuitEvent extends java.util.EventObject {
        private static final long serialVersionUID = 1L;
        public QuitEvent(Object source) {
            super(source);
        }
    }

    public static class OpenFilesEvent extends java.util.EventObject {
        private static final long serialVersionUID = 1L;
        public OpenFilesEvent(Object source) { super(source); }
        public List<File> getFiles() { return java.util.Collections.emptyList(); }
    }

    public static class OpenURIEvent extends java.util.EventObject {
        private static final long serialVersionUID = 1L;
        public OpenURIEvent(Object source) { super(source); }
        public URI getURI() { return null; }
    }
}
