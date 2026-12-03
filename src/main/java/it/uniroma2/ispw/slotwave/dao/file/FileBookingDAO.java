package it.uniroma2.ispw.slotwave.dao.file;

import it.uniroma2.ispw.slotwave.dao.BookingDAO;
import it.uniroma2.ispw.slotwave.exception.DAOException;
import it.uniroma2.ispw.slotwave.model.Booking;
import it.uniroma2.ispw.slotwave.model.BookingState;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class FileBookingDAO implements BookingDAO {
    private static final String SEPARATOR = ";";
    private static final String HEADER = "id;userId;slotId;createdAt;state";
    private static final int FIELDS = 5;

    private final Path file;

    public FileBookingDAO(Path folder) {
        this.file = folder.resolve("bookings.csv");
    }

    @Override
    public synchronized Optional<Booking> findById(String id) {
        return readWhere(b -> b.getId().equals(id)).stream().findFirst();
    }

    @Override
    public synchronized List<Booking> findBySlot(String slotId) {
        return readWhere(b -> b.getSlotId().equals(slotId));
    }

    @Override
    public synchronized List<Booking> findByUser(String userId) {
        return readWhere(b -> b.getUserId().equals(userId));
    }

    @Override
    public synchronized void save(Booking booking) {
        List<Booking> all = new ArrayList<>(readWhere(b -> !b.getId().equals(booking.getId())));
        all.add(booking);
        all.sort(Comparator.comparing(Booking::getCreatedAt));
        writeAll(all);
    }

    private List<Booking> readWhere(Predicate<Booking> filter) {
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8).stream()
                    .skip(1)
                    .filter(line -> !line.isBlank())
                    .map(FileBookingDAO::parse)
                    .filter(filter)
                    .sorted(Comparator.comparing(Booking::getCreatedAt))
                    .toList();
        } catch (IOException e) {
            throw new DAOException("Cannot read " + file, e);
        }
    }

    private void writeAll(List<Booking> bookings) {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        bookings.forEach(b -> lines.add(String.join(SEPARATOR, b.getId(), b.getUserId(), b.getSlotId(),
                b.getCreatedAt().toString(), b.getState().name())));
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Files.createDirectories(file.getParent());
            Files.write(tmp, lines, StandardCharsets.UTF_8);
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new DAOException("Cannot write " + file, e);
        }
    }

    private static Booking parse(String line) {
        String[] f = line.split(SEPARATOR, -1);
        if (f.length != FIELDS) {
            throw new DAOException("Malformed booking line: " + line);
        }
        return new Booking(f[0], f[1], f[2], LocalDateTime.parse(f[3]), BookingState.valueOf(f[4]));
    }
}
