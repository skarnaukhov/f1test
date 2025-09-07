package com.example.f1.provider;

import com.example.f1.provider.dto.ExternalDriver;
import com.example.f1.provider.dto.ExternalSession;
import com.example.f1.provider.dto.Filters;

import java.util.List;
import java.util.Map;

public interface F1Provider {
    List<ExternalSession> listSessions(Map<Filters, String> filters);
    List<ExternalDriver> listDriversForYear(int year);
}
