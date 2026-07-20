"""
Core Python logic for the launcher's tabs.
Kotlin calls into these functions via Chaquopy; all business logic
(formatting, data shaping) lives here so it stays editable in pure Python.
"""

import datetime


def get_home_summary():
    """Returns the data shown on the Home tab: current time/date string
    and a placeholder count of missed calls / upcoming events.
    Replace the stubbed values with real data once you wire up
    Android's CallLog / CalendarContract content providers from Kotlin
    and pass them into this module.
    """
    now = datetime.datetime.now()
    return {
        "time": now.strftime("%H:%M"),
        "date": now.strftime("%A, %d %B %Y"),
        "missed_calls": 0,
        "next_event": "No upcoming events",
    }


def get_weather_stub(cities=None):
    """Placeholder weather data for up to 10 cities.
    Swap this out for a real API call (e.g. via the 'requests' pip
    package declared in build.gradle) once you have an API key.
    """
    cities = cities or ["Ho Chi Minh City"]
    return [
        {"city": c, "temp_c": None, "condition": "Unknown - connect a weather API"}
        for c in cities
    ]


def format_app_entry(label, package_name):
    """Normalizes a single installed-app entry for the Programs tab grid.
    Kotlin gathers the raw (label, package_name) pairs from PackageManager
    and passes each through here so all display formatting is centralized.
    """
    return {
        "label": label.strip(),
        "package": package_name,
    }


def sort_apps(app_entries):
    """Alphabetically sorts app entries by label for the Programs grid."""
    return sorted(app_entries, key=lambda e: e["label"].lower())
