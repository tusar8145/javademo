package com.example.demo.worker.userimport;

// Excel er kono row vul hole processor eta throw kore. Step eta "skip" kore porer row e jay.
public class InvalidUserRowException extends RuntimeException {

    public InvalidUserRowException(String message) {
        super(message);
    }
}
