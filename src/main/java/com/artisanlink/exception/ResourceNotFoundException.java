package com.artisanlink.exception;

/**
 * Exception lancée lorsqu'une ressource demandée n'est pas trouvée
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resourceType, Long id) {
        super(String.format("%s avec l'ID %d n'a pas été trouvé", resourceType, id));
    }

    public ResourceNotFoundException(String resourceType, String identifier) {
        super(String.format("%s '%s' n'a pas été trouvé", resourceType, identifier));
    }
}
