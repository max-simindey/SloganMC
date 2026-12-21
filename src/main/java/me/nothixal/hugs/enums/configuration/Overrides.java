package me.nothixal.hugs.enums.configuration;

public enum Overrides {

  CHAT_MESSAGES_OVERRIDDEN("chat_messages.enabled"),
  ACTIONBAR_MESSAGES_OVERRIDDEN("actionbar_messages.enabled"),
  BOSSBAR_MESSAGES_OVERRIDDEN("bossbar_messages.enabled"),
  TITLE_MESSAGES_OVERRIDDEN("title_messages.enabled"),
  TOAST_MESSAGES_OVERRIDDEN("toast_messages.enabled"),

  PARTICLES_OVERRIDDEN("particles.enabled"),
  SOUNDS_OVERRIDDEN("sounds.enabled"),
  ;

  private final String path;

  Overrides(String path) {
    this.path = path;
  }

  public String getPath() {
    return path;
  }
}
