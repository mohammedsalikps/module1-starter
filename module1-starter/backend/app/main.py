from fastapi import FastAPI

from app.api.router import api_router
from app.core.config import get_settings
from app.core.errors import install_exception_handlers


def create_app() -> FastAPI:
    """Create the HTTP application without performing database work at import time."""
    settings = get_settings()
    application = FastAPI(title=settings.app_name, version="0.1.0")
    application.include_router(api_router, prefix="/v1")
    install_exception_handlers(application)
    return application


app = create_app()
