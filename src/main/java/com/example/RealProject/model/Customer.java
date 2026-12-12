package com.example.RealProject.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record Customer(

        @NotBlank(message = "id is required")
        @Size(max = 20, message = "id must be at most 20 characters")
        @Pattern(regexp = "^[A-Za-z0-9-]+$", message = "id may contain only letters, digits and '-'")
        String id,

        @NotBlank(message = "name is required")
        @Size(min = 2, max = 100, message = "name must be 2-100 characters")
        String name,

        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid email address")
        String email,

        @Pattern(regexp = "^\\+?[0-9]{9,15}$", message = "phone must be 9-15 digits, optionally starting with '+'")
        String phone,

        @Size(max = 255, message = "address must be at most 255 characters")
        String address,

        /** Sri Lankan NIC: old format 9 digits + V/X (e.g. 912345678V) or new format 12 digits (e.g. 199123456789). */
        @NotBlank(message = "nic is required")
        @Pattern(regexp = "^([0-9]{9}[VvXx]|[0-9]{12})$",
                message = "nic must be 9 digits followed by V/X, or 12 digits")
        String nic,

        @NotNull(message = "kyc is required")
        @Valid
        KycInfo kyc
) {

    public Customer withKyc(KycInfo newKyc) {
        return new Customer(id, name, email, phone, address, nic, newKyc);
    }
}
