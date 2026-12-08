#!/usr/bin/env bash
# Prints a Markdown table from Surefire XML reports.
# Usage: summarize-reports.sh "<title>" <reports-dir>
# In GitHub Actions append the output to "$GITHUB_STEP_SUMMARY" to show it on the run page.
set -euo pipefail

title="${1:?title}"
dir="${2:?reports dir}"

echo "### ${title}"
echo
echo "| Test class | Tests | Failures | Errors | Skipped | Time (s) |"
echo "|---|---:|---:|---:|---:|---:|"

total=0; failed=0
shopt -s nullglob
for f in "$dir"/TEST-*.xml; do
  head_line="$(grep -m1 '<testsuite ' "$f")"
  attr() { printf '%s' "$head_line" | grep -o " $1=\"[^\"]*\"" | head -1 | sed -E 's/.*="(.*)"/\1/'; }
  name="$(attr name | sed 's/.*\.//')"
  tests="$(attr tests)"; fails="$(attr failures)"; errs="$(attr errors)"; skip="$(attr skipped)"; time="$(attr time)"
  echo "| ${name} | ${tests} | ${fails} | ${errs} | ${skip} | ${time} |"
  total=$((total + tests)); failed=$((failed + fails + errs))
done

echo
if [ "$total" -eq 0 ]; then
  echo "**No reports found in \`${dir}\`.**"
elif [ "$failed" -eq 0 ]; then
  echo "**${total} tests, all passed.**"
else
  echo "**${total} tests, ${failed} failed or errored.**"
fi
