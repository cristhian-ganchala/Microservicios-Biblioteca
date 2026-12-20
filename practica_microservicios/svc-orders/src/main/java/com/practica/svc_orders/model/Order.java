package com.practica.svc_orders.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "orders")

public class Order {

    @Id
    private String id;

    private String status;
    private String date;
    private String description;
    private Long userId;

}
