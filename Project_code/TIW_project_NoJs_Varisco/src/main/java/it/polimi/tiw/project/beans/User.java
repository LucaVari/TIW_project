package it.polimi.tiw.project.beans;

public class User {
    private int id;
    private String mail;
    private String name;
    private String surname;
    private String addr_country;
    private String addr_city;
    private String addr_cap;
    private String addr_street;

    public int getId() {
        return id;
    }

    public String getMail() {
        return mail;
    }

    public String getName() {
        return name;
    }

    public String getSurname() {
        return surname;
    }

    public String getAddr_country() {
        return addr_country;
    }

    public String getAddr_city() {
        return addr_city;
    }

    public String getAddr_cap() {
        return addr_cap;
    }

    public String getAddr_street() {
        return addr_street;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public void setAddr_country(String addr_country) {
        this.addr_country = addr_country;
    }

    public void setAddr_city(String addr_city) {
        this.addr_city = addr_city;
    }

    public void setAddr_cap(String addr_cap) {
        this.addr_cap = addr_cap;
    }

    public void setAddr_street(String addr_street) {
        this.addr_street = addr_street;
    }
}
