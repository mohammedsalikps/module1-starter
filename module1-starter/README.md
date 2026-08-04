# Reflection Platform

Module 1 starter for the Reflection Platform Android app and FastAPI backend.

## Local development

1. Copy `backend/.env.example` to `backend/.env` and set local values as needed.
2. Start the API, worker, and PostgreSQL with `docker compose up --build`.
3. Check the API at `http://localhost:8000/v1/health`.

Backend checks:

```sh
cd backend
python -m pip install -e ".[dev]"
ruff check .
pytest
```

Build the Android debug APK with `cd android && gradle :app:assembleDebug`.
