#!/bin/sh
set -eu

title=$1
text=$(tail -c 3500)

printf '### %s\n```\n%s\n```\n' "$title" "$text" >> "$GITHUB_STEP_SUMMARY"
printf '::error title=%s::%s\n' "$title" "$(printf '%s\n' "$text" | sed 's/%/%25/g' | awk '{ printf "%s%%0A", $0 }')"
