package com.solvative.bookvault.common.api;

import java.util.Map;

public record ApiError(String code, String message, Map<String, String> details) {
}
