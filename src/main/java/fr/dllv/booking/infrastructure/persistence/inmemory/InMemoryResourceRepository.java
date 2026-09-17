package fr.dllv.booking.infrastructure.persistence.inmemory;

import fr.dllv.booking.domain.booking.entity.Resource;
import fr.dllv.booking.domain.booking.port.out.ResourceRepository;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryResourceRepository implements ResourceRepository {

    private final Map<String, Resource> resources = new LinkedHashMap<>();

    public void add(Resource resource) {
        resources.put(resource.id().toString(), resource);
    }

    @Override
    public Optional<Resource> ofId(ResourceId id) {
        return Optional.ofNullable(resources.get(id.toString()));
    }

    @Override
    public List<Resource> all() {
        return List.copyOf(resources.values());
    }
}
