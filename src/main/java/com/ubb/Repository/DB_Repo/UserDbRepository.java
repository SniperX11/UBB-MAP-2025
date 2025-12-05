package com.ubb.Repository.DB_Repo;

import com.ubb.Domain.Duck;
import com.ubb.Domain.Persoana;
import com.ubb.Domain.TipRata;
import com.ubb.Domain.User;
import com.ubb.Repository.Repository;
import com.ubb.Repository.paging.Page;
import com.ubb.Repository.paging.Pageable;
import com.ubb.Repository.paging.PagingRepository;
import com.ubb.Validators.Validator;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UserDbRepository implements PagingRepository<Long, User> {
    private final String url;
    private final String username;
    private final String password;
    private final Validator<User> validator;
    public UserDbRepository(String url, String username, String password, Validator<User> validator) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.validator = validator;
    }

    @Override
    public Page<User> findAll(Pageable pageable) {
        List<User> users = new ArrayList<>();

        // LIMIT = cat de mare e pagina, OFFSET = cati sarim
        String sql = "SELECT * FROM users LIMIT ? OFFSET ?";
        String countSql = "SELECT COUNT(*) AS total FROM users";

        int totalElements = 0;

        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            // Luam datele paginii
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, pageable.getPageSize());
                ps.setInt(2, pageable.getPageSize() * pageable.getPageNumber());

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        users.add(exactEntity(rs));
                    }
                }
            }
            //  Numaram totalul (pentru a sti cate pagini sunt in total)
            try (PreparedStatement psCount = connection.prepareStatement(countSql);
                 ResultSet rsCount = psCount.executeQuery()) {
                if (rsCount.next()) {
                    totalElements = rsCount.getInt("total");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new Page<>(users, totalElements);
    }
    private User exactEntity(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String userType = rs.getString("user_type");
        String username = rs.getString("username");
        String email = rs.getString("email");
        String password = rs.getString("password");

        User user;
        if ("PERSOANA".equals(userType)) {
            String nume = rs.getString("nume");
            String prenume = rs.getString("prenume");
            LocalDate dataNasterii = rs.getDate("data_nasterii").toLocalDate();
            String ocupatie = rs.getString("ocupatie");
            int nivelEmpatie = rs.getInt("nivel_empatie");
            user = new Persoana(username,email,password,nume,prenume,dataNasterii,ocupatie,nivelEmpatie);

        } else if ("DUCK".equals(userType)) {
            TipRata tipRata = TipRata.valueOf(rs.getString("tip_rata"));
            double viteza = rs.getDouble("viteza");
            double rezistenta = rs.getDouble("rezistenta");
            long cardIdLong = rs.getLong("card_id");
            Long cardId = rs.wasNull() ? null : cardIdLong;
            user = new Duck(username,email,password,tipRata,viteza,rezistenta);
            ((Duck) user).setCardId(cardId);
        }else{
            throw new SQLException("Unknown user type: " + userType);
        }
        user.setId(id);
        return user;
    }




    @Override
    public User findOne(Long id) {
        if(id==null){
            throw new IllegalArgumentException("ID-ul nu poate fi null");
        }
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
            PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setLong(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()){
                if (resultSet.next()) {
                    return exactEntity(resultSet);
                } else {
                    return null;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return  null;
    }

    @Override
    public Iterable<User> findAll() {
        Set<User> users = new HashSet<>();
        String sql = "SELECT * FROM users";
        try(Connection connection = DriverManager.getConnection(url,username,password);
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                users.add(exactEntity(resultSet));
            }

        }catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    @Override
    public User save(User entity) {
        validator.validate(entity);
        String sql="";
        if(entity instanceof Persoana){
            sql = " INSERT INTO users (user_type,username, email,password,nume,prenume,data_nasterii,ocupatie,nivel_empatie)" +
                    "VALUES ('PERSOANA',?,?,?,?,?,?,?,?) RETURNING id";
        }
        else if(entity instanceof Duck){
            sql = " INSERT INTO users (user_type,username, email,password,tip_rata,viteza,rezistenta,card_id)" +
                    "VALUES ('DUCK',?,?,?,?,?,?,?) RETURNING id";
        }

        try(Connection connection = DriverManager.getConnection(url,username,password);
            PreparedStatement ps= connection.prepareStatement(sql)){
            ps.setString(1, entity.getUsername());
            ps.setString(2, entity.getEmail());
            ps.setString(3, entity.getPassword());

            if(entity instanceof Persoana){
                Persoana persoana = (Persoana) entity;
                ps.setString(4, persoana.getNume());
                ps.setString(5, persoana.getPrenume());
                ps.setDate(6,Date.valueOf(persoana.getDataNasterii()));
                ps.setString(7, persoana.getOcupatie());
                ps.setInt(8,persoana.getNivelEmpatie());
            }else if(entity instanceof Duck){
                Duck duck = (Duck) entity;
                ps.setString(4, duck.getTipRata().toString());
                ps.setDouble(5, duck.getViteza());
                ps.setDouble(6, duck.getRezistenta());
                if(duck.getCardId()!=null){
                    ps.setLong(7, duck.getCardId());
                }else {
                    ps.setNull(7, Types.NULL);
                }
            }

            try (ResultSet resultSet = ps.executeQuery()){
                if(resultSet.next()) {
                    Long newId = resultSet.getLong("id");
                    entity.setId(newId);
                    return null; //Salvat cu succces
                }
            }

        }catch (SQLException e) {
            if(e.getSQLState().equals("23505")) {//cod de eroare PostgreSQL pentru unique_violation
                return entity; //Semnalam ca entitatea exista
            }
            e.printStackTrace();
        }
        return entity;
    }

    @Override
    public User delete(Long id) {
        if(id==null){
            throw new IllegalArgumentException("ID-ul nu poate fi null");
        }

        User user = findOne(id);

        if(user==null){
            return null;
        }

        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url,username,password);
        PreparedStatement ps = connection.prepareStatement(sql)){
            ps.setLong(1, id);
            int rowsAffected = ps.executeUpdate();
            return (rowsAffected > 0) ? user : null;
        }catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public User update(User entity) {
        validator.validate(entity);

        String sql = "";
        if (entity instanceof Persoana) {
            sql = "UPDATE users SET username = ?, email = ?, password = ?, nume = ?, prenume = ?, " +
                    "data_nasterii = ?, ocupatie = ?, nivel_empatie = ? WHERE id = ?";
        } else if (entity instanceof Duck) {
            sql = "UPDATE users SET username = ?, email = ?, password = ?, tip_rata = ?, viteza = ?, " +
                    "rezistenta = ?, card_id = ? WHERE id = ?";
        }

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, entity.getUsername());
            ps.setString(2, entity.getEmail());
            ps.setString(3, entity.getPassword());

            if (entity instanceof Persoana) {
                Persoana p = (Persoana) entity;
                ps.setString(4, p.getNume());
                ps.setString(5, p.getPrenume());
                ps.setDate(6, Date.valueOf(p.getDataNasterii()));
                ps.setString(7, p.getOcupatie());
                ps.setInt(8, p.getNivelEmpatie());
                ps.setLong(9, entity.getId());
            } else if (entity instanceof Duck) {
                Duck d = (Duck) entity;
                ps.setString(4, d.getTipRata().toString());
                ps.setDouble(5, d.getViteza());
                ps.setDouble(6, d.getRezistenta());
                if (d.getCardId() != null) {
                    ps.setLong(7, d.getCardId());
                } else {
                    ps.setNull(7, Types.BIGINT);
                }
                ps.setLong(8, entity.getId());
            }

            int rowsAffected = ps.executeUpdate();
            return (rowsAffected > 0) ? null : entity; // null daca a reusit, entitatea daca nu
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entity;
    }
}
