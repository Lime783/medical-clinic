package com.github.Lime783.medical_clinic.account.patient_account;

import com.github.Lime783.medical_clinic.account.Role;
import com.github.Lime783.medical_clinic.exceptions.ClinicError;
import com.github.Lime783.medical_clinic.exceptions.ClinicException;
import com.github.Lime783.medical_clinic.patient.Patient;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Getter
@ToString(exclude = {"email", "password"})
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "patient_accounts")
public class PatientAccount {

    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
    @MapsId
    private Patient patient;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Setter
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Role role;

    public PatientAccount(Patient patient) {
        this.patient = patient;
    }

    private void validateData(String email, String password) {
        validateEmail(email);
        validatePassword(password);
    }

    private void validateEmail(String newEmail) {
        if (newEmail.length() < 3) {
            throw new ClinicException(ClinicError.INVALID_EMAIL, "Email length should be at least 3 characters");
        }
    }

    private void validatePassword(String newPassword) {
        if (newPassword.length() < 3) {
            throw new ClinicException(ClinicError.INVALID_PASSWORD, "Password length should be at least 3 characters");
        }
    }

    public void changeEmail(String newEmail) {
        validateEmail(newEmail);
        this.email = newEmail;
    }

    public void changePassword(String newPassword) {
        validatePassword(newPassword);
        this.password = newPassword;
    }
}
