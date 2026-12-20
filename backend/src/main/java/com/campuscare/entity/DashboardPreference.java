package com.campuscare.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "dashboard_preferences")
public class DashboardPreference {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "widget_order", columnDefinition = "TEXT")
    private String widgetOrder;

    @Column(name = "hidden_widgets", columnDefinition = "TEXT")
    private String hiddenWidgets;

    @Column(name = "shortcuts_json", columnDefinition = "TEXT")
    private String shortcutsJson;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private Instant updatedAt;

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getWidgetOrder() { return widgetOrder; }
    public void setWidgetOrder(String widgetOrder) { this.widgetOrder = widgetOrder; }
    public String getHiddenWidgets() { return hiddenWidgets; }
    public void setHiddenWidgets(String hiddenWidgets) { this.hiddenWidgets = hiddenWidgets; }
    public String getShortcutsJson() { return shortcutsJson; }
    public void setShortcutsJson(String shortcutsJson) { this.shortcutsJson = shortcutsJson; }
    public Instant getUpdatedAt() { return updatedAt; }
}
