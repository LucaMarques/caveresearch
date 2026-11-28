package br.edu.ifpb.caveresearch.exception;

public class InvalidFileException extends RuntimeException {
    public InvalidFileException(String message){
        super(message);
    }
}
