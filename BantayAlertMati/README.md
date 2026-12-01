## Bantay Alert Mati City

Bantay Alert Mati City is a lightweight community safety and incident
reporting system tailored for barangay-level use. It ships with a desktop
GUI (built with Tkinter) plus an SQLite data layer so you can register
residents, capture incident reports, and monitor the current status of
cases without needing an internet connection.

### Features
- Resident registration with duplicate-email protection
- SHA-256 password hashing (ready for login enhancements)
- Incident logging with urgency and status tracking
- Dashboard with quick stats and searchable tables
- Export-friendly SQLite database (`bantay_alert.db`)

### Getting Started
1. **Prerequisites**
   - Python 3.10+
   - Tkinter ships with the standard CPython installer. If your Python
     build excluded Tkinter, install the `python3-tk` package (Linux) or
     re-run the Windows installer and enable Tcl/Tk.

2. **Run the app**
   ```bash
   python app.py
   ```

3. **Next steps**
   - Customize barangay lists, incident categories, or statuses.
   - Wire up SMS/email alerts from `services.py`.
   - Containerize the app or embed it in PyInstaller for deployment.

### Project Layout
```
BantayAlertMati/
├─ app.py               # GUI entry point
├─ README.md
├─ bantay_alert/
│  ├─ __init__.py
│  ├─ database.py       # SQLite helpers
│  └─ services.py       # Registration & incident logic
└─ assets/              # (optional) place icons, audio cues, etc.
```

Feel free to build on this foundation—add login workflows, analytics
widgets, multi-user sync, or integrate with the actual Bantay Alert SMS
gateway when ready.

