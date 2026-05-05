package com.demo.service;

import com.demo.model.ParentAccount;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;

public class JsonStorage<T> {
    private  ObjectMapper mapper;
    private  File jsonFile;
    private  TypeReference<T> typeRef;

    public JsonStorage(String filePath,TypeReference<T> typeRef){
        this.typeRef = typeRef;
        this.jsonFile = new File(filePath);
        this.mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        this.mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public T load(){
        try{
            if (!jsonFile.exists()||jsonFile.length()==0){
                return null;
            }
            return mapper.readValue(jsonFile,typeRef);
        }catch (IOException err){
            throw new RuntimeException(err);
        }
    }

    public void save(T data){
        try{
            mapper.writeValue(jsonFile,data);
        }catch (IOException err){
            throw new RuntimeException(err);
        }
    }


}
