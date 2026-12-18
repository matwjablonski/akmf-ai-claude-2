#!/usr/bin/env bash
# PostToolUse (Edit|Write): po edycji pliku .java w repo sprawdza kompilację Maven.
# Inne pliki pomija bez uruchamiania Mavena. Każde uruchomienie Mavena zapisuje
# w target/claude-hook.log (katalog ignorowany przez Git).
set -u
root="${CLAUDE_PROJECT_DIR:-$(pwd)}"
file=$(jq -r '.tool_input.file_path // .tool_response.filePath // empty')

case "$file" in
  "$root"/*.java) ;;
  *) exit 0 ;;
esac

cd "$root" || exit 0
mkdir -p target
log=target/claude-hook.log
echo "$(date '+%F %T') maven start: ${file#"$root"/}" >> "$log"

# -o: bez sieci; test-compile obejmuje kod główny i testy.
if out=$(mvn -q -o -B test-compile 2>&1); then
  echo "$(date '+%F %T') maven ok" >> "$log"
  exit 0
fi

echo "$(date '+%F %T') maven FAILED" >> "$log"
{
  echo "Kompilacja Maven nie powiodła się po edycji ${file#"$root"/}:"
  printf '%s\n' "$out" | grep -E '^\[ERROR\] .*\.java' | head -n 10
} >&2
exit 2
