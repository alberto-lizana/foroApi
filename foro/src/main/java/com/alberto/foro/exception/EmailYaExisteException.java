package com.alberto.foro.exception;

public class EmailYaExisteException extends RuntimeException {

    public EmailYaExisteException(String message){
        super(message);
    }
    
}
