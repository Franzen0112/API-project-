from __future__ import annotations

import sqlite3
from pathlib import Path
from typing import Iterable, List, Optional

DB_NAME = "bantay_alert.db"


class Database:
    """Lightweight SQLite wrapper with schema bootstrap."""

    def __init__(self, db_path: Optional[Path] = None) -> None:
        project_root = Path(__file__).resolve().parent.parent
        self.db_path = Path(db_path or project_root / DB_NAME)
        self.db_path.parent.mkdir(parents=True, exist_ok=True)

        self.connection = sqlite3.connect(self.db_path)
        self.connection.row_factory = sqlite3.Row
        self._create_tables()

    def _create_tables(self) -> None:
        cursor = self.connection.cursor()
        cursor.executescript(
            """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                first_name TEXT NOT NULL,
                last_name TEXT NOT NULL,
                email TEXT NOT NULL UNIQUE,
                contact_number TEXT,
                barangay TEXT,
                password_hash TEXT NOT NULL,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP
            );

            CREATE TABLE IF NOT EXISTS incidents (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                reporter_id INTEGER NOT NULL,
                incident_type TEXT NOT NULL,
                location TEXT NOT NULL,
                description TEXT,
                urgency TEXT NOT NULL,
                status TEXT NOT NULL DEFAULT 'Pending',
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (reporter_id) REFERENCES users(id)
            );
            """
        )
        self.connection.commit()

    def add_user(
        self,
        first_name: str,
        last_name: str,
        email: str,
        contact_number: str,
        barangay: str,
        password_hash: str,
    ) -> int:
        cursor = self.connection.cursor()
        cursor.execute(
            """
            INSERT INTO users (
                first_name, last_name, email,
                contact_number, barangay, password_hash
            )
            VALUES (?, ?, ?, ?, ?, ?)
            """,
            (
                first_name.strip(),
                last_name.strip(),
                email.lower().strip(),
                contact_number.strip(),
                barangay.strip(),
                password_hash,
            ),
        )
        self.connection.commit()
        return cursor.lastrowid

    def get_users(self) -> List[sqlite3.Row]:
        cursor = self.connection.cursor()
        cursor.execute(
            "SELECT id, first_name, last_name, email, contact_number, barangay, created_at "
            "FROM users ORDER BY created_at DESC"
        )
        return cursor.fetchall()

    def find_user_by_email(self, email: str) -> Optional[sqlite3.Row]:
        cursor = self.connection.cursor()
        cursor.execute("SELECT * FROM users WHERE email = ?", (email.lower().strip(),))
        return cursor.fetchone()

    def add_incident(
        self,
        reporter_id: int,
        incident_type: str,
        location: str,
        description: str,
        urgency: str,
        status: str,
    ) -> int:
        cursor = self.connection.cursor()
        cursor.execute(
            """
            INSERT INTO incidents (
                reporter_id, incident_type, location,
                description, urgency, status
            )
            VALUES (?, ?, ?, ?, ?, ?)
            """,
            (
                reporter_id,
                incident_type.strip(),
                location.strip(),
                description.strip(),
                urgency,
                status,
            ),
        )
        self.connection.commit()
        return cursor.lastrowid

    def update_incident_status(self, incident_id: int, status: str) -> None:
        cursor = self.connection.cursor()
        cursor.execute(
            """
            UPDATE incidents
            SET status = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """,
            (status.strip(), incident_id),
        )
        self.connection.commit()

    def get_incidents(self, limit: Optional[int] = None) -> List[sqlite3.Row]:
        cursor = self.connection.cursor()
        query = (
            "SELECT incidents.*, "
            "users.first_name || ' ' || users.last_name AS reporter_name "
            "FROM incidents "
            "JOIN users ON users.id = incidents.reporter_id "
            "ORDER BY incidents.created_at DESC"
        )
        if limit:
            query += " LIMIT ?"
            cursor.execute(query, (limit,))
        else:
            cursor.execute(query)
        return cursor.fetchall()

    def count(self, table: str) -> int:
        cursor = self.connection.cursor()
        cursor.execute(f"SELECT COUNT(*) as total FROM {table}")
        return cursor.fetchone()[0]

    def close(self) -> None:
        self.connection.close()


def seed_demo_data(db: Database) -> None:
    """Populate a few demo rows when the tables are empty."""

    if db.count("users") == 0:
        db.add_user(
            "Juan",
            "Dela Cruz",
            "juan@example.com",
            "09171234567",
            "Barangay Central",
            "demo-hash",
        )
        db.add_user(
            "Maria",
            "Santos",
            "maria@example.com",
            "09991234567",
            "Barangay Dawan",
            "demo-hash",
        )

    if db.count("incidents") == 0:
        db.add_incident(
            reporter_id=1,
            incident_type="Fire",
            location="Purok 3, Brgy. Central",
            description="Small residential fire, contained.",
            urgency="High",
            status="Responding",
        )
        db.add_incident(
            reporter_id=2,
            incident_type="Medical",
            location="Brgy. Dawan Gym",
            description="Fainted during sports event.",
            urgency="Medium",
            status="Pending",
        )

