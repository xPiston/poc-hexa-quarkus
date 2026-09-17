package fr.dllv.booking.infrastructure.persistence.jpa;

import fr.dllv.booking.domain.booking.entity.Resource;
import fr.dllv.booking.domain.booking.port.out.ResourceRepository;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import fr.dllv.booking.infrastructure.persistence.jpa.entity.ResourceRecord;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public final class JpaResourceRepository implements ResourceRepository {

    private final EntityManager em;

    public JpaResourceRepository(EntityManager em) {
        this.em = em;
    }

    @Override
    public Optional<Resource> ofId(ResourceId id) {
        ResourceRecord record = em.find(ResourceRecord.class, id.toString());
        return Optional.ofNullable(record).map(this::toDomain);
    }

    @Override
    public List<Resource> all() {
        return em.createQuery("select r from ResourceRecord r order by r.name asc", ResourceRecord.class)
                .getResultList()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private Resource toDomain(ResourceRecord record) {
        return Resource.create(ResourceId.fromString(record.id), record.name, record.capacity);
    }
}
