package it.uniroma2.ispw.slotwave.util;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public final class StandardStreams {
    private static final PrintStream OUTPUT = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);

    private StandardStreams() {
    }

    public static PrintStream output() {
        return OUTPUT;
    }
}
