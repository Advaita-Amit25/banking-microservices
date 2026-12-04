package com.nagarro.springbatch.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Table
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Food {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;
    @Column(name = "First_Name")
    private String firstName;
    @Column(name = "Gender")
    private String gender;
    @Column(name = "City")
    private String city;
    @Column(name = "frequency")
    private String frequency;
    @Column(name = "item")
    private String item;
    @Column(name = "spends")
    private double spends;



}
