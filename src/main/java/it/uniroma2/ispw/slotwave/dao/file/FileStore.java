package it.uniroma2.ispw.slotwave.dao.file;

import it.uniroma2.ispw.slotwave.dao.memory.InMemoryStore;
import it.uniroma2.ispw.slotwave.exception.DAOException;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public final class FileStore<T extends Serializable> extends InMemoryStore<T> {
    private static final ObjectInputFilter FILTER = ObjectInputFilter.Config.createFilter(
            "it.uniroma2.ispw.slotwave.model.*;java.time.*;java.util.*;java.lang.*;!*");

    private final Path file;
    private final Class<T> type;

    public FileStore(Path folder, String name, Class<T> type, Function<T, String> idOf) {
        super(idOf);
        this.file = folder.resolve(name + ".dat");
        this.type = type;
        load();
    }

    @Override
    public synchronized void save(T entity) {
        super.save(entity);
        flush();
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try (InputStream in = Files.newInputStream(file); ObjectInputStream ois = new ObjectInputStream(in)) {
            ois.setObjectInputFilter(FILTER);
            Object read = ois.readObject();
            if (!(read instanceof Map<?, ?> raw)) {
                throw new DAOException("Unexpected content in " + file);
            }
            Map<String, T> rows = new LinkedHashMap<>();
            for (Map.Entry<?, ?> e : raw.entrySet()) {
                rows.put(String.valueOf(e.getKey()), type.cast(e.getValue()));
            }
            loadAll(rows);
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new DAOException("Cannot read " + file, e);
        }
    }

    private void flush() {
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Files.createDirectories(file.getParent());
            try (OutputStream out = Files.newOutputStream(tmp); ObjectOutputStream oos = new ObjectOutputStream(out)) {
                oos.writeObject(new LinkedHashMap<>(snapshot()));
            }
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new DAOException("Cannot write " + file, e);
        }
    }
}
