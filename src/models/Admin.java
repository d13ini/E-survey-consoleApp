package models;

public class Admin extends User {
    private String password;

    public Admin(int id, String name, String password) {
        super(id, name);
        if (password == null || password.isBlank())
            throw new IllegalArgumentException("Fjalëkalimi nuk mund të jetë bosh.");
        this.password = password;
    }

    public Admin(String name, String password) {
        super(name);
        if (password == null || password.isBlank())
            throw new IllegalArgumentException("Fjalëkalimi nuk mund të jetë bosh.");
        this.password = password;
    }

    public boolean authenticate(String password) {
        return this.password.equals(password);
    }

    public String getPassword() { return password; }

    public void setPassword(String password) {
        if (password == null || password.isBlank())
            throw new IllegalArgumentException("Fjalëkalimi i ri nuk mund të jetë bosh.");
        this.password = password;
    }

    @Override
    public void display() {
        System.out.println("Admin [#" + getId() + "]: " + getName());
    }

    @Override
    public String toString() {
        return "Admin{id=" + getId() + ", name='" + getName() + "'}";
    }
}