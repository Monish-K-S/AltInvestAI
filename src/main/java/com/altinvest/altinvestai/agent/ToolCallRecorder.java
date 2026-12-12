package com.altinvest.altinvestai.agent;

import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Component
public class ToolCallRecorder {

    private final ThreadLocal<Set<String>> calls = ThreadLocal.withInitial(LinkedHashSet::new);

    public void record(String toolName) {
        calls.get().add(toolName);
    }

    public List<String> drain() {
        List<String> used = List.copyOf(calls.get());
        calls.remove();
        return used;
    }

    public void clear() {
        calls.remove();
    }
}
