# Backend

The backend is a FastAPI modular monolith. Each feature package owns its
tables and follows router → service → repository layering as it is introduced.

Run local checks with `python -m pip install -e ".[dev]" && ruff check . && pytest`.
