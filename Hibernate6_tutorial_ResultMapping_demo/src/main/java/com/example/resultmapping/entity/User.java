package com.example.resultmapping.entity;

import jakarta.persistence.Entity;
import java.io.Serializable;

/**
 * User エンティティクラス。
 * テーブル名・カラム定義は orm.xml に外出し。
 */
@Entity
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long    id;
    private String  name;
    private String  email;
    private Integer age;
    private String  department;

    public User() {}

    public User(String name, String email, Integer age, String department) {
        this.name       = name;
        this.email      = email;
        this.age        = age;
        this.department = department;
    }

    public Long    getId()                          { return id; }
    public void    setId(Long id)                   { this.id = id; }
    public String  getName()                        { return name; }
    public void    setName(String name)             { this.name = name; }
    public String  getEmail()                       { return email; }
    public void    setEmail(String email)           { this.email = email; }
    public Integer getAge()                         { return age; }
    public void    setAge(Integer age)              { this.age = age; }
    public String  getDepartment()                  { return department; }
    public void    setDepartment(String department) { this.department = department; }

    @Override
    public String toString() {
        return "User{id=" + id + ", name='" + name + "', email='" + email
                + "', age=" + age + ", department='" + department + "'}";
    }
}
