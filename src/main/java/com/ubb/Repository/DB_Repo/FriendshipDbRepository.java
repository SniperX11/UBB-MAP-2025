package com.ubb.Repository.DB_Repo;

import com.ubb.Domain.Friendship;
import com.ubb.Domain.Tuple;
import com.ubb.Repository.Repository;
import com.ubb.Validators.Validator;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public class FriendshipDbRepository implements Repository<Tuple<Long,Long>, Friendship> {
    private final String url;
    private final String username;
    private final String password;
    private final Validator<Friendship> validator;

    public FriendshipDbRepository(String url, String username, String password, Validator<Friendship> validator) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.validator = validator;
    }


    private Friendship extractEntity(ResultSet rs) throws SQLException {
        Long id1= rs.getLong("id1");
        Long id2= rs.getLong("id2");
        LocalDateTime friends_from= rs.getTimestamp("friends_from").toLocalDateTime();
        return new Friendship(id1, id2, friends_from);
    }

    @Override
    public Friendship findOne(Tuple<Long, Long> id) {
        if (id == null) {
            throw new IllegalArgumentException("Id nu opoate fi null");
        }
        String sql = "SELECT * FROM friendships WHERE id1= ? AND id2= ?";
        try(Connection conn = DriverManager.getConnection(url, username, password);
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1,id.getE1());
            ps.setLong(2,id.getE2());
            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return extractEntity(rs);
                }
            }

        }catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Iterable<Friendship> findAll() {
        Set<Friendship> prietenii = new HashSet<>();
        String sql = "SELECT * FROM friendships";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                prietenii.add(extractEntity(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return prietenii;
    }

    @Override
    public Friendship save(Friendship entity) {
        validator.validate(entity);
        String sql = "INSERT INTO friendships (id1, id2, friends_from) VALUES (?, ?, ?)";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, entity.getUserId1());
            ps.setLong(2, entity.getUserId2());
            ps.setTimestamp(3, Timestamp.valueOf(entity.getFriendsFrom()));

            int rowsAffected = ps.executeUpdate();
            return (rowsAffected > 0) ? null : entity;
        } catch (SQLException e) {
            // Verificam violare de cheie primara (prietenia exista)
            if (e.getSQLState().equals("23505")) {
                return entity;
            }
            e.printStackTrace();
        }
        return entity;
    }

    @Override
    public Friendship delete(Tuple<Long, Long> id) {
        if (id == null) {
            throw new IllegalArgumentException("ID-ul nu poate fi null!");
        }
        Friendship prietenie = findOne(id);
        if (prietenie == null) {
            return null; // Nu există
        }

        String sql = "DELETE FROM friendships WHERE id1 = ? AND id2 = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id.getE1());
            ps.setLong(2, id.getE2());
            int rowsAffected = ps.executeUpdate();
            return (rowsAffected > 0) ? prietenie : null;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Friendship update(Friendship entity) {
        // O prietenie nu prea poate fi actualizata (poate doar data)
        // Dacă am vrea sa actualizam data:
        validator.validate(entity);
        String sql = "UPDATE friendships SET friends_from = ? WHERE id1 = ? AND id2 = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(entity.getFriendsFrom()));
            ps.setLong(2, entity.getUserId1());
            ps.setLong(3, entity.getUserId2());

            int rowsAffected = ps.executeUpdate();
            return (rowsAffected > 0) ? null : entity;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entity;
    }
}
