package com.campus.lostfound;
import jakarta.persistence.*;
import java.time.*;
import lombok.*;

@Entity @Getter @Setter
public class Item {
    public enum Type { LOST, FOUND }
    public enum Status { OPEN, RETURNED }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) private User owner;
    @Enumerated(EnumType.STRING) private Type type;
    @Enumerated(EnumType.STRING) private Status status = Status.OPEN;
    private String category, name, color, building, detail, imageUrl;
    @Column(length = 2000) private String description;
    private LocalDate eventDate;
    private LocalDateTime createdAt = LocalDateTime.now();
}
