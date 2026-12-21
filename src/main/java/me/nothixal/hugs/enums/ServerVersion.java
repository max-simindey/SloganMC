package me.nothixal.hugs.enums;

public enum ServerVersion {

  VERSION1_7("v1_7", "1.7", false),
  VERSION1_8("v1_8", "1.8",false),
  VERSION1_9("v1_9", "1.9",false),
  VERSION1_10("v1_10", "1.10",false),
  VERSION1_11("v1_11", "1.11",false),
  VERSION1_12("v1_12", "1.12",false),
  VERSION1_13R2("v1_13_R2", "1.13", false),
  VERSION1_14R1("v1_14_R1", "1.14", true),
  VERSION1_15R1("v1_15_R1", "1.15", true),
  VERSION1_16R1("v1_16_R1", "1.16.1", true),
  VERSION1_16R2("v1_16_R2", "1.16.2", true),
  VERSION1_16R3("v1_16_R3", "1.16.5", true),
  VERSION1_17R1("v1_17_R1", "1.17.1", true),
  VERSION1_18R1("v1_18_R1", "1.18.1", true),
  VERSION1_18R2("v1_18_R2", "1.18.2", true),
  VERSION1_19R1("v1_19_R1", "1.19.2", true),
  VERSION1_19R2("v1_19_R2", "1.19.3", true),
  VERSION1_19R3("v1_19_R3", "1.19.4", true),
  VERSION1_20R1("v1_21_R5", "1.20", true),

  NOT_SUPPORTED("Not Supported", "Not Supported",false),
  UNKNOWN("UNKNOWN", "UNKNOWN",false),
  ;

  private final String value;
  private final String displayValue;
  private final boolean isSupported;

  ServerVersion(String value, String displayValue, boolean isSupported) {
    this.value = value;
    this.displayValue = displayValue;
    this.isSupported = isSupported;
  }

  public String getValue() {
    return value;
  }

  public String getDisplayValue() {
    return displayValue;
  }

  public boolean isSupported() {
    return isSupported;
  }
}
