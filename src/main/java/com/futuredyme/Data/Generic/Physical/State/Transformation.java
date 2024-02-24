package com.futuredyme.Data.Generic.Physical.State;

import com.futuredyme.Data.Generic.Physical.State.Vector;
import jakarta.persistence.*;

@Embeddable
public class Transformation {
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "deltaX", column = @Column(name = "displacementX")),
            @AttributeOverride(name = "deltaY", column = @Column(name = "displacementY")),
            @AttributeOverride(name = "deltaZ", column = @Column(name = "displacementZ"))
    })
    private Vector displacement = new Vector();
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "deltaX", column = @Column(name = "rotationX")),
            @AttributeOverride(name = "deltaY", column = @Column(name = "rotationY")),
            @AttributeOverride(name = "deltaZ", column = @Column(name = "rotationZ"))
    })
    private Vector rotation = new Vector();
    @Column(name = "attached", nullable = false)
    private Boolean attached = false;

    public Transformation(Boolean attached) {
        this.attached = attached;
    }

    public Transformation() {
    }

    public Vector getDisplacement() {
        return displacement;
    }

    public void setDisplacement(Vector displacement) {
        this.displacement = displacement;
    }

    public Vector getRotation() {
        return rotation;
    }

    public void setRotation(Vector rotation) {
        this.rotation = rotation;
    }

    public Boolean getAttached() {
        return attached;
    }

    public void setAttached(Boolean attached) {
        this.attached = attached;
    }


}