package com.models;

public abstract class Person {
    Integer personId;
    String name;
    String mail;
    String adddress;
    String phone;

    public Person() {
    }

    public Person(Integer personId, String name, String mail, String adddress, String phone) {
        this.personId = personId;
        this.name = name;
        this.mail = mail;
        this.adddress = adddress;
        this.phone = phone;
    }

    public Integer getPersonId() {
        return personId;
    }

    public String getMail() {
        return mail;
    }

    public String getAdddress() {
        return adddress;
    }

    public String getPhone() {
        return phone;
    }

    public String getName() {
        return name;
    }

    public void setAdddress(String adddress) {
        this.adddress = adddress;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    
}
