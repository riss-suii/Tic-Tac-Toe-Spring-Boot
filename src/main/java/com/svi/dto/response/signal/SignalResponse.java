package com.svi.dto.response.signal;

import java.util.List;

public record SignalResponse(String key, int round, List<String> rematch, List<String> leave, String msg) {
}
