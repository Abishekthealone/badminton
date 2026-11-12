package com.badminton.winzz.exeception;

public class ForbiddenOperationException extends RuntimeException{

    public ForbiddenOperationException(String message){
        super(message);
    }

}
