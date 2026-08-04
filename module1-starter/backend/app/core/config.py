from functools import lru_cache

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    """Runtime configuration loaded from environment variables or a local .env file."""

    model_config = SettingsConfigDict(env_file=".env", env_file_encoding="utf-8", extra="ignore")

    app_name: str = "Reflection Platform API"
    environment: str = "development"
    database_url: str = "postgresql+psycopg://reflection:reflection@localhost:5432/reflection"


@lru_cache
def get_settings() -> Settings:
    return Settings()
