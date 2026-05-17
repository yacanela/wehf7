package org.example.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class House implements Serializable {
    private static final long serialVersionUID = 1L;
    private String cadastralNumber;
    private String address;
    private Person headOfHouse;
    private List<Flat> flats;

    public House() {
        this.flats = new ArrayList<>();
    }

    @JsonCreator
    public House(@JsonProperty("cadastralNumber") String cadastralNumber,
                 @JsonProperty("address") String address,
                 @JsonProperty("headOfHouse") Person headOfHouse) {
        this.cadastralNumber = cadastralNumber;
        this.address = address;
        this.headOfHouse = headOfHouse;
        this.flats = new ArrayList<>();
    }

    public String getCadastralNumber() {
        return cadastralNumber;
    }

    public String getAddress() {
        return address;
    }

    public Person getHeadOfHouse() {
        return headOfHouse;
    }

    public List<Flat> getFlats() {
        return new ArrayList<>(flats);
    }

    public void setCadastralNumber(String cadastralNumber) {
        this.cadastralNumber = cadastralNumber;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setHeadOfHouse(Person headOfHouse) {
        this.headOfHouse = headOfHouse;
    }

    public void setFlats(List<Flat> flats) {
        this.flats = new ArrayList<>(flats);
    }

    public void addFlat(Flat f) {
        flats.add(f);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof House)) return false;
        House house = (House) o;
        return Objects.equals(cadastralNumber, house.cadastralNumber) &&
                Objects.equals(address, house.address) &&
                Objects.equals(headOfHouse, house.headOfHouse) &&
                Objects.equals(flats, house.flats);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cadastralNumber, address, headOfHouse, flats);
    }
}