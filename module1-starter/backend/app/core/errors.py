from fastapi import FastAPI, HTTPException, Request
from fastapi.responses import JSONResponse
from pydantic import BaseModel
from starlette.status import HTTP_500_INTERNAL_SERVER_ERROR


class ErrorEnvelope(BaseModel):
    code: str
    message: str
    retriable: bool


def install_exception_handlers(application: FastAPI) -> None:
    """Keep API errors in the product's stable envelope from the first endpoint."""

    @application.exception_handler(HTTPException)
    async def http_exception_handler(_: Request, exc: HTTPException) -> JSONResponse:
        message = exc.detail if isinstance(exc.detail, str) else "Request failed."
        body = ErrorEnvelope(code="http_error", message=message, retriable=False)
        return JSONResponse(status_code=exc.status_code, content=body.model_dump())

    @application.exception_handler(Exception)
    async def unhandled_exception_handler(_: Request, __: Exception) -> JSONResponse:
        body = ErrorEnvelope(
            code="internal_error",
            message="Unexpected server error.",
            retriable=True,
        )
        return JSONResponse(status_code=HTTP_500_INTERNAL_SERVER_ERROR, content=body.model_dump())
