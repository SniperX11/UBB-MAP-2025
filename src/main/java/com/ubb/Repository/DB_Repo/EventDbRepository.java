package com.ubb.Repository.DB_Repo;

import com.ubb.Domain.Event;
import com.ubb.Domain.RaceEvent;
import com.ubb.Repository.Repository;
import com.ubb.Validators.Validator;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public class EventDbRepository implements Repository<Long,Event> {
    private final String url;
    private final String username;
    private final String password;
    private final Validator<Event> validator;

    public EventDbRepository(String url, String username, String password, Validator<Event> validator) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.validator = validator;
    }

    /**
     * Incarca lista de abonati (ID-uri de utilizatori) pentru un eveniment dat
     */
    private Set<Long> loadSubscribers(Long eventId, Connection connection) throws SQLException {
        Set<Long> subscribers = new HashSet<>();
        String sql = "SELECT user_id FROM event_subscribers WHERE event_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    subscribers.add(rs.getLong("user_id"));
                }
            }
        }
        return subscribers;
    }

    /**
     * Salveaza lista de abonati pentru un eveniment dat
     * Sterge mai intai abonatii vechi si apoi ii insereaza pe cei noi
     */
    private void saveSubscribers(Long eventId, Set<Long> subscribers, Connection connection) throws SQLException {
        //  Sterge abonatii existenti
        String sqlDelete = "DELETE FROM event_subscribers WHERE event_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sqlDelete)) {
            ps.setLong(1, eventId);
            ps.executeUpdate();
        }

        //  Insereaza abonatii noi
        String sqlInsert = "INSERT INTO event_subscribers (event_id, user_id) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sqlInsert)) {
            for (Long userId : subscribers) {
                ps.setLong(1, eventId);
                ps.setLong(2, userId);
                ps.addBatch(); // Adauga comanda in batch
            }
            ps.executeBatch(); // Executa toate comenzile dintr-o data
        }
    }

    private Event extractEntity(ResultSet rs, Connection connection) throws SQLException {
        Long id = rs.getLong("id");
        String eventType = rs.getString("event_type").trim();
        String name = rs.getString("name");
        String description = rs.getString("description");
        LocalDateTime createdTime = rs.getTimestamp("created_time").toLocalDateTime();

        // Incarcam abonatii folosind aceeasi conexiune
        Set<Long> subscribers = loadSubscribers(id, connection);

        Event event;
        if ("RACE".equals(eventType)) {
            int buoys = rs.getInt("number_of_buoys");
            event = new RaceEvent(name, description, createdTime, subscribers, buoys);
        } else if ("GENERIC".equals(eventType)) {
            event = new Event(name, description, createdTime, subscribers);
        }else{
            throw new SQLException("Tip de eveniment necunoscut în baza de date: '" + eventType + "'");
        }
        event.setId(id);
        return event;
    }

    @Override
    public Event findOne(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID-ul nu poate fi null!");
        }
        String sql = "SELECT * FROM events WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Trimitem conexiunea pentru a incarca si abonatii
                    return extractEntity(rs, connection);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Iterable<Event> findAll() {
        Set<Event> events = new HashSet<>();
        String sql = "SELECT * FROM events";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                events.add(extractEntity(rs, connection));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return events;
    }

    @Override
    public Event save(Event entity) {
        validator.validate(entity);
        String sql = "";
        String eventType = "";
        if (entity instanceof RaceEvent) {
            sql = "INSERT INTO events (event_type, name, description, created_time, number_of_buoys) " +
                    "VALUES ('RACE', ?, ?, ?, ?) RETURNING id";
            eventType = "RACE";
        } else {
            sql = "INSERT INTO events (event_type, name, description, created_time) " +
                    "VALUES ('GENERIC', ?, ?, ?) RETURNING id";
            eventType = "GENERIC";
        }

        Connection connection = null;
        try {
            connection = DriverManager.getConnection(url, username, password);
            // Incepem o tranzactie (pentru a salva Event si Abonatii)
            connection.setAutoCommit(false);

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, entity.getName());
                ps.setString(2, entity.getDescription());
                ps.setTimestamp(3, Timestamp.valueOf(entity.getTimestamp()));
                if ("RACE".equals(eventType)) {
                    ps.setInt(4, ((RaceEvent) entity).getNumberofbalize());
                }

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Long newId = rs.getLong("id");
                        entity.setId(newId);
                        // Acum salvam abonatii (lista e goala la creare, dar o facem pentru consistenta)
                        saveSubscribers(newId, entity.getSubscribers(), connection);
                        connection.commit(); // Finalizam tranzactia
                        return null; // Salvat cu succes
                    }
                }
            }
        } catch (SQLException e) {
            try {
                if (connection != null) connection.rollback(); // Anulam tranzactia
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                if (connection != null) {
                    connection.setAutoCommit(true);
                    connection.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return entity;
    }

    @Override
    public Event delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID-ul nu poate fi null!");
        }
        Event event = findOne(id);
        if (event == null) {
            return null; // Nu exista
        }

        // Tabelul event_subscribers va fi sters automat (ON DELETE CASCADE)
        // Trebuie să stergem doar din events
        String sql = "DELETE FROM events WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            int rowsAffected = ps.executeUpdate();
            return (rowsAffected > 0) ? event : null;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Event update(Event entity) {
        validator.validate(entity);
        String sql = "";
        String eventType = "";
        if (entity instanceof RaceEvent) {
            sql = "UPDATE events SET name = ?, description = ?, created_time = ?, number_of_buoys = ? WHERE id = ?";
            eventType = "RACE";
        } else {
            sql = "UPDATE events SET name = ?, description = ?, created_time = ? WHERE id = ?";
            eventType = "GENERIC";
        }

        Connection connection = null;
        try {
            connection = DriverManager.getConnection(url, username, password);
            connection.setAutoCommit(false);

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, entity.getName());
                ps.setString(2, entity.getDescription());
                ps.setTimestamp(3, Timestamp.valueOf(entity.getTimestamp()));
                if ("RACE".equals(eventType)) {
                    ps.setInt(4, ((RaceEvent) entity).getNumberofbalize());
                    ps.setLong(5, entity.getId());
                } else {
                    ps.setLong(4, entity.getId());
                }

                int rowsAffected = ps.executeUpdate();
                if (rowsAffected > 0) {
                    // Actualizam lista de abonati
                    saveSubscribers(entity.getId(), entity.getSubscribers(), connection);
                    connection.commit(); // Finalizam tranzactia
                    return null; // Actualizat cu succes
                } else {
                    connection.rollback(); // Nu s-a gasit, anulam
                    return entity; // Nu s-a gasit
                }
            }
        } catch (SQLException e) {
            try {
                if (connection != null) connection.rollback(); // Anulam tranzactia
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                if (connection != null) {
                    connection.setAutoCommit(true);
                    connection.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return entity;
    }
}
