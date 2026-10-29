package com.bulcartech.web.validation;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;

/** Offline snapshot published by INEI/MINSA on the national open-data platform. */
public final class GeographyCatalog {
    public record Place(String ubigeo, String departamento, String provincia, String distrito) { }
    private static final GeographyCatalog INSTANCE = new GeographyCatalog();
    private final List<Place> places;
    private final Set<String> keys;

    private GeographyCatalog() {
        try (var stream = Objects.requireNonNull(getClass().getResourceAsStream("/catalogos/ubigeos.csv"));
             var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            places = reader.lines().skip(1).filter(line -> !line.isBlank()).map(line -> {
                String[] columns = line.split(";", -1);
                if (columns.length != 4) throw new IllegalStateException("Catálogo de ubicaciones inválido");
                return new Place(columns[0].trim(), columns[1].trim(), columns[2].trim(), columns[3].trim());
            }).toList();
            var index = new HashSet<String>();
            for (var place : places) index.add(key(place.departamento(), place.provincia(), place.distrito()));
            keys = Set.copyOf(index);
        } catch (IOException exception) { throw new UncheckedIOException(exception); }
    }

    public static GeographyCatalog instance() { return INSTANCE; }
    public List<Place> places() { return places; }
    public boolean contains(String department, String province, String district) {
        return keys.contains(key(department, province, district));
    }
    private static String key(String... fields) {
        return Arrays.stream(fields).map(value -> Normalizer.normalize(value == null ? "" : value.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replaceAll("\\s+", " ").toUpperCase(Locale.ROOT)).reduce((a,b) -> a+"|"+b).orElse("");
    }
}
