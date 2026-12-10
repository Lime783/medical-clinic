package com.github.Lime783.medical_clinic.account.doctor_account;

import com.github.Lime783.medical_clinic.account.Role;
import com.github.Lime783.medical_clinic.doctor.Doctor;
import com.github.Lime783.medical_clinic.exceptions.ClinicError;
import com.github.Lime783.medical_clinic.exceptions.ClinicException;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Getter
@ToString(exclude = {"email", "password"})
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "doctor_accounts")
public class DoctorAccount {

    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
    @MapsId
    private Doctor doctor;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Setter
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Role role;

    public DoctorAccount(Doctor doctor) {
        this.doctor = doctor;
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
