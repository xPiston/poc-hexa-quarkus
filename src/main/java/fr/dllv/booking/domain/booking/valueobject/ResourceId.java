package fr.dllv.booking.domain.booking.valueobject;

import fr.dllv.booking.domain.shared.valueobject.Identifier;

public final class ResourceId extends Identifier {

    private ResourceId(String value) {
        super(value);
    }

    public static ResourceId fromString(String value) {
        return new ResourceId(requireValidUuid(ResourceId.class, value));
    }

    public static ResourceId generate() {
        return new ResourceId(generateUuidV4());
    }
}
