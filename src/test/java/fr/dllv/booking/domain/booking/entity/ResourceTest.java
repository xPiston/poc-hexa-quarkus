package fr.dllv.booking.domain.booking.entity;

import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ResourceTest {

    @Test
    void it_creates_a_resource_with_default_capacity_of_one() {
        Resource resource = Resource.create(ResourceId.generate(), "Salle Everest");

        assertThat(resource.name()).isEqualTo("Salle Everest");
        assertThat(resource.capacity()).isEqualTo(1);
    }

    @Test
    void it_rejects_an_empty_name() {
        assertThatThrownBy(() -> Resource.create(ResourceId.generate(), "   "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void it_rejects_a_capacity_below_one() {
        assertThatThrownBy(() -> Resource.create(ResourceId.generate(), "Salle", 0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
