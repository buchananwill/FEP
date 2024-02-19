package com.futuredyme.Data.Generic.MetaData.Relationships;

import jakarta.persistence.*;

@Entity
@Table(name = "force_graph_attributes")
public class ForceGraphAttributes {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "center_strength")
    private Float centerStrength;

    @Column(name = "collide_strength")
    private Float collideStrength;

    @Column(name = "link_distance")
    private Float linkDistance;

    @Column(name = "link_strength")
    private Float linkStrength;

    @Column(name = "many_body_strength")
    private Float manyBodyStrength;

    @Column(name = "many_body_theta")
    private Float manyBodyTheta;

    @Column(name = "many_body_min_distance")
    private Float manyBodyMinDistance;

    @Column(name = "many_body_max_distance")
    private Float manyBodyMaxDistance;

    @Column(name = "force_x_strength")
    private Float forceXStrength;

    @Column(name = "force_y_strength")
    private Float forceYStrength;

    @Column(name = "force_radial_strength")
    private Float forceRadialStrength;

    @Column(name = "force_radial_x")
    private Float forceRadialXRelative;

    @Column(name = "force_radial_y")
    private Float forceRadialYRelative;



    public Float getForceRadialYRelative() {
        return forceRadialYRelative;
    }

    public void setForceRadialYRelative(Float forceRadialYRelative) {
        this.forceRadialYRelative = forceRadialYRelative;
    }

    public Float getForceRadialXRelative() {
        return forceRadialXRelative;
    }

    public void setForceRadialXRelative(Float forceRadialXRelative) {
        this.forceRadialXRelative = forceRadialXRelative;
    }

    public Float getForceRadialStrength() {
        return forceRadialStrength;
    }

    public void setForceRadialStrength(Float forceRadialStrength) {
        this.forceRadialStrength = forceRadialStrength;
    }

    public Float getForceYStrength() {
        return forceYStrength;
    }

    public void setForceYStrength(Float forceYStrength) {
        this.forceYStrength = forceYStrength;
    }

    public Float getForceXStrength() {
        return forceXStrength;
    }

    public void setForceXStrength(Float forceXStrength) {
        this.forceXStrength = forceXStrength;
    }

    public Float getManyBodyMaxDistance() {
        return manyBodyMaxDistance;
    }

    public void setManyBodyMaxDistance(Float manyBodyMaxDistance) {
        this.manyBodyMaxDistance = manyBodyMaxDistance;
    }

    public Float getManyBodyMinDistance() {
        return manyBodyMinDistance;
    }

    public void setManyBodyMinDistance(Float manyBodyMinDistance) {
        this.manyBodyMinDistance = manyBodyMinDistance;
    }

    public Float getManyBodyTheta() {
        return manyBodyTheta;
    }

    public void setManyBodyTheta(Float manyBodyTheta) {
        this.manyBodyTheta = manyBodyTheta;
    }

    public Float getManyBodyStrength() {
        return manyBodyStrength;
    }

    public void setManyBodyStrength(Float manyBodyStrength) {
        this.manyBodyStrength = manyBodyStrength;
    }

    public Float getLinkStrength() {
        return linkStrength;
    }

    public void setLinkStrength(Float linkStrength) {
        this.linkStrength = linkStrength;
    }

    public Float getLinkDistance() {
        return linkDistance;
    }

    public void setLinkDistance(Float linkDistance) {
        this.linkDistance = linkDistance;
    }

    public Float getCollideStrength() {
        return collideStrength;
    }

    public void setCollideStrength(Float collideStrength) {
        this.collideStrength = collideStrength;
    }

    public Float getCenterStrength() {
        return centerStrength;
    }

    public void setCenterStrength(Float centerStrength) {
        this.centerStrength = centerStrength;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}