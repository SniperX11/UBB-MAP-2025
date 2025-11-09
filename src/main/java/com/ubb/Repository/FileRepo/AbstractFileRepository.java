package com.ubb.Repository.FileRepo;

import com.ubb.Domain.Entity;
import com.ubb.Repository.InMemoryRepository;
import com.ubb.Validators.Validator;

import java.io.*;
import java.util.List;
import java.util.Arrays;

public abstract class AbstractFileRepository<ID, E extends Entity<ID>> extends InMemoryRepository<ID, E> {
    String filename;
    public AbstractFileRepository(String filename,Validator<E> validator) {
        super(validator);
        this.filename=filename;
        loadFromFile();
    }

    private void loadFromFile(){
       try(BufferedReader br = new BufferedReader(new FileReader(filename))){
              String line;
              while((line=br.readLine())!=null){
                List<String> atributes = Arrays.asList(line.split(";"));
                E entity=extractEntity(atributes);
                super.save(entity);
              }
       }catch (FileNotFoundException e){
           throw new RuntimeException("File not found: "+ filename);
       }catch (IOException e){
              throw new RuntimeException("Error reading file: "+ filename);
       }
    }
    protected abstract E extractEntity(List<String> atributes);

    protected abstract String createEntityAsString(E entity);

    @Override
    public E save(E entity) {
        E result= super.save(entity);
        if(result==null){
            writeToFile();
        }
        return result;
    }


    @Override
    public E delete(ID id) {
        E result= super.delete(id);
        if(result!=null){
            writeToFile();
        }
        return result;
    }

    @Override
    public E update(E entity) {
        E result= super.update(entity);
        if(result==null){
            writeToFile();
        }
        return result;
    }


    protected void writeToFile(){
        try(BufferedWriter bw = new BufferedWriter(new FileWriter(filename))){
            for(E entity: findAll()){
                String entityString=createEntityAsString(entity);
                bw.write(entityString);
                bw.newLine();
            }
        }catch (IOException e){
            throw new RuntimeException("Error writing to file: "+ filename);
        }
    };
}
