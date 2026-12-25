#!/usr/bin/env bash
# CI has no TMDb key, so this checks the parts of the app that work without one.
source "$(dirname "$0")/lib.sh"

launch
shot welcome "Current movies and TV shows"
TAP_WAIT=4 tap "Next →"
shot search "Actor search"
TAP_WAIT=8 tap "Skip"
shot missing-key "Add TMDB_API_KEY to local.properties and build the app again."
tap "Favorites"
shot favorites "No movie favorites yet"
