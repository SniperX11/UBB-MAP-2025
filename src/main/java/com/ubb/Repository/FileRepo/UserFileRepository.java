package com.ubb.Repository.FileRepo;

import com.ubb.Domain.*;
import com.ubb.Validators.Validator;

import java.util.List;

public class UserFileRepository extends AbstractFileRepository<Long, User> {

    public UserFileRepository(String fileName, Validator<User> validator) {
        super(fileName, validator);
    }

    @Override
    protected User extractEntity(List<String> atributes) {
        //Primul atribut este tipul : "P" (Persoana) sau "D" (Duck)
        String type = atributes.get(0);
        Long id = Long.parseLong(atributes.get(1));
        String username = atributes.get(2);
        String email = atributes.get(3);
        String password = atributes.get(4);

        User user;
        if (type.equals("P")) {
            //Persoana
            String nume = atributes.get(5);
            String prenume = atributes.get(6);
            String dataNasterii = atributes.get(7);
            String ocupatie = atributes.get(8);
            int nivelEmpatie = Integer.parseInt(atributes.get(9));

            user = new Persoana(username, email, password, nume, prenume, java.time.LocalDate.parse(dataNasterii), ocupatie, nivelEmpatie);
        } else {
            //Duck
            TipRata tipRata = TipRata.valueOf(atributes.get(5));
            double viteza = Double.parseDouble(atributes.get(6));
            double rezistenta = Double.parseDouble(atributes.get(7));
            user = new Duck(username, email, password, tipRata, viteza, rezistenta);
            if(atributes.size()>8 && atributes.get(8)!=null && !atributes.get(8).equals("null")) {
                ((Duck) user ).setCardId(Long.parseLong(atributes.get(8)));
            }

        }
        user.setId(id);
        return user;
    }

    @Override
    protected String createEntityAsString(User entity) {
        StringBuilder sb = new StringBuilder();
        if (entity instanceof Persoana) {
            Persoana p = (Persoana) entity;
            sb.append("P").append(";");
            sb.append(p.getId()).append(";");
            sb.append(p.getUsername()).append(";");
            sb.append(p.getEmail()).append(";");
            sb.append(p.getPassword()).append(";");
            sb.append(p.getNume()).append(";");
            sb.append(p.getPrenume()).append(";");
            sb.append(p.getDataNasterii().toString()).append(";");
            sb.append(p.getOcupatie()).append(";");
            sb.append(p.getNivelEmpatie());
        } else if (entity instanceof Duck) {
            Duck d = (Duck) entity;
            sb.append("D").append(";");
            sb.append(d.getId()).append(";");
            sb.append(d.getUsername()).append(";");
            sb.append(d.getEmail()).append(";");
            sb.append(d.getPassword()).append(";");
            sb.append(d.getTipRata().name()).append(";");
            sb.append(d.getViteza()).append(";");
            sb.append(d.getRezistenta());
        }
        return sb.toString();
    }
}
