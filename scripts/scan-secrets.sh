#!/usr/bin/env bash
set -euo pipefail
cd "$(git rev-parse --show-toplevel)"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
mkdir -p "$work/tree"
git archive HEAD | tar -x -C "$work/tree"
if command -v gitleaks >/dev/null 2>&1; then
  tool=$(command -v gitleaks)
else
  if [[ "$(uname -sm)" != "Linux x86_64" ]]; then
    echo "Install Gitleaks for this platform." >&2
    exit 1
  fi
  curl -fsSL --retry 2 https://github.com/gitleaks/gitleaks/releases/download/v8.28.0/gitleaks_8.28.0_linux_x64.tar.gz -o "$work/archive"
  echo "a65b5253807a68ac0cafa4414031fd740aeb55f54fb7e55f386acb52e6a840eb  $work/archive" | sha256sum -c -
  tar -xzf "$work/archive" -C "$work" gitleaks
  tool="$work/gitleaks"
fi
"$tool" dir --redact --no-banner "$work/tree"
