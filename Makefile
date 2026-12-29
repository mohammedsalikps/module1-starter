.PHONY: backend-lint backend-test android-build

backend-lint:

	cd backend && ruff check .

backend-test:

	cd backend && pytest

android-build:

	cd android && gradle --no-daemon :app:assembleDebug
