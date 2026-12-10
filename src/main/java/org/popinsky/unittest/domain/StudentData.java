package org.popinsky.unittest.domain;

import org.popinsky.unittest.Gender;

public record StudentData(Long id, String name, String email, Gender gender) {
    public StudentData withId(Long newId) {
        return new StudentData(newId, name, email, gender);
    }
}
