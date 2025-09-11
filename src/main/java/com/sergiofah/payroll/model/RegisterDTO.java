package com.sergiofah.payroll.model;

public record RegisterDTO(String login, String password, UserRole role) {
}
