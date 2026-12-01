"""
Core package for the Bantay Alert Mati City desktop application.

Exposes convenience factory helpers so the GUI can import them without
directly touching lower-level modules.
"""

from .database import Database
from .services import RegistrationService, IncidentService

__all__ = [
    "Database",
    "RegistrationService",
    "IncidentService",
]

