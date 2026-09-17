package fr.dllv.booking.infrastructure.persistence.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "resources")
public class ResourceRecord {

    @Id
    @Column(length = 36)
    public String id;

    @Column(length = 255, nullable = false)
    public String name;

    @Column(nullable = false)
    public int capacity;
}
