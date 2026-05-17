package org.example.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Flat implements Serializable {
    private static final long serialVersionUID = 1L;
    private int number;
    private double area;
    private List<Person> owners;

    public Flat() {
        this.owners = new ArrayList<>();
    }

    @JsonCreator
    public Flat(@JsonProperty("number") int number,
                @JsonProperty("area") double area) {
        this.number = number;
        this.area = area;
        this.owners = new ArrayList<>();
    }

    public Flat(int number, double area, List<Person> owners) {
        this.number = number;
        this.area = area;
        this.owners = new ArrayList<>(owners);
    }

    public int getNumber() {
        return number;
    }

    public double getArea() {
        return area;
    }

    public List<Person> getOwners() {
        return new ArrayList<>(owners);
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public void setArea(double area) {
        this.area = area;
    }

    public void setOwners(List<Person> owners) {
        this.owners = new ArrayList<>(owners);
    }

    public void addOwner(Person p) {
        owners.add(p);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Flat)) return false;
        Flat flat = (Flat) o;
        return number == flat.number &&
                Double.compare(flat.area, area) == 0 &&
                Objects.equals(owners, flat.owners);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number, area, owners);
    }
}