package com.ubb.Repository.DB_Repo;

import com.ubb.Domain.Message;
import com.ubb.Repository.Repository;
import com.ubb.Validators.Validator;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public class MessageDbRepository implements Repository<Long, Message> {
    private final String url;
    private final String username;
    private final String password;
    private final Validator<Message> validator;

    public MessageDbRepository(String url, String username, String password, Validator<Message> validator) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.validator = validator;
    }

    private Message extractEntity(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        Long fromId = rs.getLong("from_id");
        Long toId = rs.getLong("to_id");
        String content = rs.getString("content");
        LocalDateTime timestamp = rs.getTimestamp("timestamp").toLocalDateTime();
        Message msg = new Message(fromId, toId, content, timestamp);
        msg.setId(id);
        return msg;
    }

    @Override
    public Message findOne(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID-ul nu poate fi null");
        }
        String sql = "SELECT * FROM messages WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractEntity(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Iterable<Message> findAll() {
        Set<Message> messages = new HashSet<>();
        String sql = "SELECT * FROM messages";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                messages.add(extractEntity(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return messages;
    }

    @Override
    public Message save(Message entity) {
        validator.validate(entity);
        String sql = "INSERT INTO messages (from_id, to_id, content, timestamp) VALUES (?, ?, ?, ?) RETURNING id";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, entity.getFromId());
            ps.setLong(2, entity.getToId());
            ps.setString(3, entity.getContent());
            ps.setTimestamp(4, Timestamp.valueOf(entity.getTimestamp()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Long newId = rs.getLong("id");
                    entity.setId(newId);
                    return null; // Salvat cu succes
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entity;
    }

    @Override
    public Message delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID-ul nu poate fi null!");
        }
        Message msg = findOne(id);
        if (msg == null) {
            return null; // Nu exista
        }
        String sql = "DELETE FROM messages WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            int rowsAffected = ps.executeUpdate();
            return (rowsAffected > 0) ? msg : null;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Message update(Message entity) {
        validator.validate(entity);
        String sql = "UPDATE messages SET from_id = ?, to_id = ?, content = ?, timestamp = ? WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, entity.getFromId());
            ps.setLong(2, entity.getToId());
            ps.setString(3, entity.getContent());
            ps.setTimestamp(4, Timestamp.valueOf(entity.getTimestamp()));
            ps.setLong(5, entity.getId());

            int rowsAffected = ps.executeUpdate();
            return (rowsAffected > 0) ? null : entity;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entity;
    }
}
