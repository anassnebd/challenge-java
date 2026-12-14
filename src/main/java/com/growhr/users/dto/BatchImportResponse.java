package com.growhr.users.dto;

public record BatchImportResponse(int total, int imported, int notImported) {
}
