package models;

import interfaces.Displayable;
import utils.IdGenerator;

import java.io.Serializable;
import java.util.Objects;

public class User implements Displayable, Serializable {
    protected final int id;
    protected String name;

    public User(int id, String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Emri i userit nuk mund të jetë bosh.");
        this.id = id;
        this.name = name;
    }

    public User(String name) {
        this(IdGenerator.getInstance().nextId(), name);
    }

    public int getId()      { return id; }
    public String getName() { return name; }

    public void setName(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Emri nuk mund të jetë bosh.");
        this.name = name;
    }

    @Override
    public void display() {
        System.out.println("User [#" + id + "]: " + name);
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", name='" + name + "'}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User user)) return false;
        return id == user.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}