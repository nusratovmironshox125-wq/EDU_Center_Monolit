package uz.educenter.common.directory;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;

/**
 * Read-only view of a parent-student link (the auth module writes {@code parent_student}).
 */
@Getter
@Entity
@Immutable
@Table(name = "parent_student")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ParentChild {

    @EmbeddedId
    private ParentChildId id;

    public ParentChild(ParentChildId id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof ParentChild that && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
