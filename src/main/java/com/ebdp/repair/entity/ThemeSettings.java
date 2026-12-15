package com.ebdp.repair.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Admin-controlled global theme settings applied dynamically across all pages.
 */
@Entity
@Table(name = "theme_settings")
public class ThemeSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "theme_id")
    private Long id;

    @Column(name = "theme_name", nullable = false, length = 60)
    private String themeName = "EBDP Orange & Navy";

    @Column(name = "primary_color", nullable = false, length = 20)
    private String primaryColor = "#f97316";

    @Column(name = "primary_dark_color", nullable = false, length = 20)
    private String primaryDarkColor = "#ea580c";

    @Column(name = "navy_color", nullable = false, length = 20)
    private String navyColor = "#13293d";

    @Column(name = "bg_color", nullable = false, length = 20)
    private String bgColor = "#f4f7fa";

    @Column(name = "card_color", nullable = false, length = 20)
    private String cardColor = "#ffffff";

    @Column(name = "text_color", nullable = false, length = 20)
    private String textColor = "#1e293b";

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Long getId() { return id; }

    public String getThemeName() { return themeName; }
    public void setThemeName(String themeName) { this.themeName = themeName; }

    public String getPrimaryColor() { return primaryColor; }
    public void setPrimaryColor(String primaryColor) { this.primaryColor = primaryColor; }

    public String getPrimaryDarkColor() { return primaryDarkColor; }
    public void setPrimaryDarkColor(String primaryDarkColor) { this.primaryDarkColor = primaryDarkColor; }

    public String getNavyColor() { return navyColor; }
    public void setNavyColor(String navyColor) { this.navyColor = navyColor; }

    public String getBgColor() { return bgColor; }
    public void setBgColor(String bgColor) { this.bgColor = bgColor; }

    public String getCardColor() { return cardColor; }
    public void setCardColor(String cardColor) { this.cardColor = cardColor; }

    public String getTextColor() { return textColor; }
    public void setTextColor(String textColor) { this.textColor = textColor; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
