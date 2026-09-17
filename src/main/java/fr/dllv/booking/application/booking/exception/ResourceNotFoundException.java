package fr.dllv.booking.application.booking.exception;

import fr.dllv.booking.domain.booking.valueobject.ResourceId;

public final class ResourceNotFoundException extends RuntimeException {

    private ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException withId(ResourceId id) {
        return new ResourceNotFoundException("Ressource introuvable : %s.".formatted(id));
    }
}
