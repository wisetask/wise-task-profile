package ru.leti.wise.task.profile.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.CreationTimestamp;


@Data
@Entity
@Table(name = "profile")
public class ProfileEntity {

    @Id
    private UUID id;

    private String email;

    @Column(name = "profile_password")
    private String profilePassword;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    private String patronymic;

    @Column(name = "is_external")
    private Boolean isExternal;

    @CreationTimestamp
    @Column(name = "created_at")
    private Instant createdAt;

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<RoleMappingEntity> roles = new ArrayList<>();  

    public void addRole(Role role){
        RoleMappingEntity mapping = new RoleMappingEntity();
        mapping.setRole(role);
        mapping.setProfile(this);
        this.roles.add(mapping);
    }
}
