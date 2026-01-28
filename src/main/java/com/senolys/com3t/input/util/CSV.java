package com.senolys.com3t.input.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CSV {

    public static List<List<String>> read(final InputStream inputStream, final String separator) throws IOException {

        final List<List<String>> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            for (;;) {
                final String line = reader.readLine();
                if (line == null) {
                    break;
                }
                lines.add(Arrays.asList(line.split(separator)));
            }
            return lines;
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

}
