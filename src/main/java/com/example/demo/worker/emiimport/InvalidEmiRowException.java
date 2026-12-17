package com.example.demo.worker.emiimport;

// Excel row er data-i vul (user_id number na, date vul format). Ei row skip hoy.
public class InvalidEmiRowException extends RuntimeException {

    public InvalidEmiRowException(String message) {
        super(message);
    }
}
