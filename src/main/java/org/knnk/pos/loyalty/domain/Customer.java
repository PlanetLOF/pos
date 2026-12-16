package org.knnk.pos.loyalty.domain;
import jakarta.persistence.*;
import org.knnk.pos.common.domain.BaseEntity;
@Entity @Table(name="customers")
public class Customer extends BaseEntity {
    @Column(name="first_name", nullable=false) private String firstName;
    @Column(name="last_name", nullable=false) private String lastName;
    @Column(unique=true) private String email;
    private String phone;
    public String getFirstName() { return firstName; } public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; } public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; } public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; } public void setPhone(String phone) { this.phone = phone; }
}
