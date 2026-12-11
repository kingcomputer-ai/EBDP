package com.ebdp.model;

import jakarta.persistence.*;

@Entity
@Table(name = "platform_settings")
public class PlatformSettings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "settings_json", nullable = false, columnDefinition = "TEXT")
    private String settingsJson;

    public PlatformSettings() {}
    public PlatformSettings(String settingsJson) { this.settingsJson = settingsJson; }
    public Long getId() { return id; }
    public String getSettingsJson() { return settingsJson; }
    public void setSettingsJson(String settingsJson) { this.settingsJson = settingsJson; }
}
