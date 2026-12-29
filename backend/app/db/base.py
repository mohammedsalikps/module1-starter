from sqlalchemy.orm import DeclarativeBase


class Base(DeclarativeBase):
    """Base metadata registered with Alembic as feature tables are added."""
