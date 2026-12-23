package com.github.srwaggon.mmorpg;

public record Config(
    String env,
    int port,
    int tickRateMs
) {

  public static Config load() {
    return new Config(
        getEnv("APP_ENV", "dev"),
        Integer.parseInt(getEnv("PORT", "8080")),
        Integer.parseInt(getEnv("TICK_RATE_MS", "50"))
    );
  }

  public boolean isDev() {
    return "dev".equalsIgnoreCase(env);
  }

  private static String getEnv(String key, String defaultValue) {
    String value = System.getenv(key);
    return (value == null || value.isBlank()) ? defaultValue : value;
  }

  public String dataDir() {
    return getEnv("DATA_DIR", "data");
  }
}
