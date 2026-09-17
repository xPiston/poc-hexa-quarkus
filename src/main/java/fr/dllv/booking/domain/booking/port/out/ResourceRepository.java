package fr.dllv.booking.domain.booking.port.out;

import fr.dllv.booking.domain.booking.entity.Resource;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;

import java.util.List;
import java.util.Optional;

/**
 * Port sortant : acces aux ressources reservables.
 */
public interface ResourceRepository {

    Optional<Resource> ofId(ResourceId id);

    List<Resource> all();
}
