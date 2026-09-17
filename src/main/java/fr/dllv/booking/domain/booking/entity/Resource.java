package fr.dllv.booking.domain.booking.entity;

import fr.dllv.booking.domain.booking.valueobject.ResourceId;

/**
 * Ressource reservable (salle, praticien, materiel...). Entite de reference.
 *
 * `capacity` = nombre de reservations confirmees pouvant coexister sur des
 * creneaux qui se chevauchent. Une salle de reunion classique a une capacite
 * de 1 ; un court de tennis partageable, une piscine, etc. peuvent avoir N.
 * Ce parametre garde le domaine GENERIQUE (l'un des objectifs du POC).
 *
 * Aucune logique de persistance ici : pas d'Active Record, pas d'extends
 * Entity. L'entite ne sait pas qu'elle sera un jour stockee.
 */
public final class Resource {

    private final ResourceId id;
    private final String name;
    private final int capacity;

    private Resource(ResourceId id, String name, int capacity) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
    }

    public static Resource create(ResourceId id, String name, int capacity) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de la ressource ne peut pas etre vide.");
        }
        if (capacity < 1) {
            throw new IllegalArgumentException("La capacite d'une ressource doit etre >= 1.");
        }

        return new Resource(id, name, capacity);
    }

    public static Resource create(ResourceId id, String name) {
        return create(id, name, 1);
    }

    public ResourceId id() {
        return id;
    }

    public String name() {
        return name;
    }

    public int capacity() {
        return capacity;
    }
}
