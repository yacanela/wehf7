package org.example.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public class Person implements Serializable {
    private static final long serialVersionUID = 1L;
    private String lastName;
    private String firstName;
    private String patronymic;
    private LocalDate birthDate;

    public Person() {
    }

    @JsonCreator
    public Person(@JsonProperty("lastName") String lastName,
                  @JsonProperty("firstName") String firstName,
                  @JsonProperty("patronymic") String patronymic,
                  @JsonProperty("birthDate") LocalDate birthDate) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.patronymic = patronymic;
        this.birthDate = birthDate;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getPatronymic() {
        return patronymic;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setPatronymic(String patronymic) {
        this.patronymic = patronymic;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Person)) return false;
        Person p = (Person) o;
        return Objects.equals(lastName, p.lastName) &&
                Objects.equals(firstName, p.firstName) &&
                Objects.equals(patronymic, p.patronymic) &&
                Objects.equals(birthDate, p.birthDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lastName, firstName, patronymic, birthDate);
    }

    @Override
    public String toString() {
        return String.format("%s %s %s", lastName, firstName, patronymic);
    }
}