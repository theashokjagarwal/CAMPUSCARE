package com.campuscare.util;

import com.campuscare.entity.ComplaintCategory;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Local, privacy-safe smart triage helper.
 * Suggests category and priority from text keywords without sending any
 * confidential student data to external AI services.
 */
public final class SmartTriageUtil {

    private static final List<String> URGENT_TERMS = List.of(
            "harassment", "ragging", "threat", "assault", "unsafe", "abuse", "fire", "emergency", "stalk", "electric shock"
    );
    private static final List<String> HIGH_TERMS = List.of(
            "urgent", "immediately", "broken", "not working", "flicker", "leak", "outage", "exam", "wifi", "water", "cooler", "security"
    );
    private static final List<String> LOW_TERMS = List.of(
            "suggestion", "request", "parking", "bicycle", "additional", "extra", "minor", "textbook", "idea"
    );
    private static final Set<String> STOP_WORDS = Set.of(
            "the", "and", "for", "with", "that", "this", "from", "have", "has", "was", "were", "are", "not", "but", "into", "about", "our", "your"
    );

    private SmartTriageUtil() {}

    public static String suggestCategory(String text, List<ComplaintCategory> categories) {
        if (text == null || text.isBlank() || categories == null) return "Other";
        String lower = text.toLowerCase(Locale.ROOT);
        String bestName = "Other";
        int bestScore = 0;

        for (ComplaintCategory cat : categories) {
            if (!Boolean.TRUE.equals(cat.getIsActive()) || cat.getKeywords() == null) continue;
            int score = 0;
            for (String kw : cat.getKeywords().split(",")) {
                String k = kw.trim().toLowerCase(Locale.ROOT);
                if (!k.isEmpty() && lower.contains(k)) {
                    score += (k.contains(" ") ? 2 : 1);
                }
            }
            if (score > bestScore) {
                bestScore = score;
                bestName = cat.getName();
            }
        }
        return bestName;
    }

    public static String suggestPriority(String text, String categoryDefault) {
        if (text == null || text.isBlank()) return categoryDefault != null ? categoryDefault : "MEDIUM";
        String lower = text.toLowerCase(Locale.ROOT);
        for (String term : URGENT_TERMS) if (lower.contains(term)) return "URGENT";
        for (String term : HIGH_TERMS) if (lower.contains(term)) return "HIGH";
        for (String term : LOW_TERMS) if (lower.contains(term)) return "LOW";
        return categoryDefault != null ? categoryDefault : "MEDIUM";
    }

    /**
     * Computes Jaccard token similarity (0.0 to 1.0) for duplicate detection.
     */
    public static double similarity(String a, String b) {
        Set<String> sa = tokenize(a);
        Set<String> sb = tokenize(b);
        if (sa.isEmpty() || sb.isEmpty()) return 0.0;
        Set<String> intersection = new HashSet<>(sa);
        intersection.retainAll(sb);
        Set<String> union = new HashSet<>(sa);
        union.addAll(sb);
        return (double) intersection.size() / union.size();
    }

    private static Set<String> tokenize(String text) {
        if (text == null) return Set.of();
        return Arrays.stream(text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9\\s]", " ").split("\\s+"))
                .filter(w -> w.length() >= 3 && !STOP_WORDS.contains(w))
                .collect(Collectors.toSet());
    }
}
