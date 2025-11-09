package com.ubb.Repository.DB_Repo;

import com.ubb.Repository.Repository;
import com.ubb.Domain.Card;
import com.ubb.Validators.Validator;

import java.sql.*;
import java.util.HashSet;
import java.util.Set;

public class CardDbRepository implements Repository<Long,Card> {
    private final String url;
    private final String username;
    private final String password;
    private final Validator<Card> validator;

    public CardDbRepository(String url, String username, String password, Validator<Card> validator) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.validator = validator;
    }

    private Card extractEntity(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String nume = rs.getString("nume_card");
        Card card = new Card(nume);
        card.setId(id);
        return card;
    }

    @Override
    public Card findOne(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID-ul nu poate fi null!");
        }
        String sql = "SELECT * FROM cards WHERE id = ?";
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
    public Iterable<Card> findAll() {
        Set<Card> cards = new HashSet<>();
        String sql = "SELECT * FROM cards";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cards.add(extractEntity(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return cards;
    }

    @Override
    public Card save(Card entity) {
        validator.validate(entity);
        String sql = "INSERT INTO cards (nume_card) VALUES (?) RETURNING id";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, entity.getNumeCard());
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
    public Card delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID-ul nu poate fi null!");
        }
        Card card = findOne(id);
        if (card == null) {
            return null; // Nu exista
        }

        String sql = "DELETE FROM cards WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            int rowsAffected = ps.executeUpdate();
            return (rowsAffected > 0) ? card : null;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Card update(Card entity) {
        validator.validate(entity);
        String sql = "UPDATE cards SET nume_card = ? WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, entity.getNumeCard());
            ps.setLong(2, entity.getId());
            int rowsAffected = ps.executeUpdate();
            return (rowsAffected > 0) ? null : entity;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entity;
    }
}
