
package com.votezy.votezy_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "VOTEZY_ACCOUNTS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserAccount {

    @Column(length = 120)
    private String requestedName;

    @Column(length = 120)
    private String requestedParty;


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @JsonIgnore
    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountRole role;

    @OneToOne
    @JoinColumn(name = "voter_id", unique = true)
    private Voter voter;

    @OneToOne
    @JoinColumn(name = "candidate_id", unique = true)
    private Candidate candidate;

    @Column(nullable = false)
    private boolean approved = false;

    @Column(nullable = false)
    private boolean active = true;
}
