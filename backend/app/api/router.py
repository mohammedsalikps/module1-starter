from fastapi import APIRouter

from app.core.config import get_settings

api_router = APIRouter()


@api_router.get("/health", tags=["system"])
def health_check() -> dict[str, str]:
    """Return a lightweight liveness response that does not require a database query."""
    return {"status": "ok", "environment": get_settings().environment}
