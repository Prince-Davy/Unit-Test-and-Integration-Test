package org.popinsky.unittest.model;

import jakarta.persistence.*;
import lombok.*;
import org.popinsky.unittest.Gender;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Student {
    @Id
    @SequenceGenerator(name="student_sequence", sequenceName="student_sequence", allocationSize=1)
    @GeneratedValue(generator="student_sequence", strategy=GenerationType.SEQUENCE)
    private Long id;
    @Column(nullable=false, length=120)
    private String name;
    @Column(nullable=false, unique=true, length=254)
    private String email;
    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private Gender gender;

    public Student(String name, String email, Gender gender) {
        this.name=name; this.email=email; this.gender=gender;
    }
}
