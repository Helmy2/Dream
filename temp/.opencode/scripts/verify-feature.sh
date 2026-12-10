#!/usr/bin/env bash
# Verifies that a feature follows Dream's structure and, unless --quick is given, that the project
# builds and its tests pass. Read-only apart from build output.
#
# Usage: .opencode/scripts/verify-feature.sh <feature-name> [options]
#   <feature-name>     lowercase, hyphenated, e.g. `expense` or `expense-details`
#   --quick            structural checks only (seconds); skips builds and tests
#   --no-ios           treat the feature as Android-only (skips iOS checks)
#   --ios-dir <Dir>    SwiftUI folder under iosApp/src (default: PascalCase of the feature name)
#   --simulator <name> iOS simulator name for Swift tests (default: first available iPhone)
#   -h, --help
#
# Also checks every module in settings.gradle.kts for a README.md (R1, R2).
# Output: one line per check: passed / FAILED / warning / not applicable / not run.
# Exit code: 0 when nothing FAILED and, in a full run, nothing was left "not run"; 1 otherwise.
# Warnings never fail the run; read them anyway. --quick always reports B1 as not run and can still exit 0.
#
# Needs bash, grep, find, sed, awk and python3 (for Localizable.xcstrings). Works with macOS bash 3.2.

set -u

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$ROOT" || exit 2

usage() { sed -n '2,19p' "$0" | sed 's/^# \{0,1\}//'; exit "${1:-2}"; }

FEATURE=""; QUICK=false; IOS=auto; IOS_DIR=""; SIM=""
while [ $# -gt 0 ]; do
  case "$1" in
    --quick) QUICK=true; shift ;;
    --no-ios) IOS=no; shift ;;
    --ios-dir) [ $# -ge 2 ] || usage; IOS_DIR="$2"; shift 2 ;;
    --simulator) [ $# -ge 2 ] || usage; SIM="$2"; shift 2 ;;
    -h|--help) usage 0 ;;
    -*) echo "Unknown option: $1" >&2; usage ;;
    *) [ -z "$FEATURE" ] || usage; FEATURE="$1"; shift ;;
  esac
done
[ -n "$FEATURE" ] || usage
if ! printf '%s' "$FEATURE" | grep -Eq '^[a-z][a-z0-9]*(-[a-z0-9]+)*$'; then
  echo "Invalid feature name '$FEATURE': use lowercase words separated by hyphens (e.g. expense-details)." >&2
  exit 2
fi

F="$FEATURE"
PREFIX="$(printf '%s' "$F" | tr '-' '_')_"
# Gradle typesafe accessor stem: expense-details -> expenseDetails (projects.feature.expenseDetailsData)
CAMEL="$(printf '%s' "$F" | awk -F- '{ s=$1; for (i=2; i<=NF; i++) s=s toupper(substr($i,1,1)) substr($i,2); print s }')"
if [ -z "$IOS_DIR" ]; then
  IFS='-' read -r -a _parts <<< "$F"
  for _p in "${_parts[@]}"; do IOS_DIR="${IOS_DIR}$(printf '%s' "${_p:0:1}" | tr '[:lower:]' '[:upper:]')${_p:1}"; done
fi

PASSED=0; FAILED=0; WARNED=0; NA=0; NOTRUN=0
emit() { # status id message
  case "$1" in
    ok)   PASSED=$((PASSED + 1)); printf 'passed          %-5s %s\n' "$2" "$3" ;;
    fail) FAILED=$((FAILED + 1)); printf 'FAILED          %-5s %s\n' "$2" "$3" ;;
    warn) WARNED=$((WARNED + 1)); printf 'warning         %-5s %s\n' "$2" "$3" ;;
    na)   NA=$((NA + 1));         printf 'not applicable  %-5s %s\n' "$2" "$3" ;;
    nr)   NOTRUN=$((NOTRUN + 1)); printf 'not run         %-5s %s\n' "$2" "$3" ;;
  esac
}

LAYERS="domain data api impl"
mod_dir() { printf 'feature/%s-%s' "$F" "$1"; }
has_mod() { [ -f "$(mod_dir "$1")/build.gradle.kts" ]; }
acc() { printf 'projects.feature.%s%s' "$CAMEL" "$(printf '%s' "$1" | awk '{ print toupper(substr($0,1,1)) substr($0,2) }')"; }  # layer -> accessor
acc_re() { printf '%s([^A-Za-z0-9]|$)' "$(acc "$1" | sed 's/\./\\./g')"; }  # accessor as a whole-word regex
src_dirs() { # existing main source sets of a layer module (commonMain, androidMain, iosMain, ...)
  for d in "$(mod_dir "$1")"/src/*Main; do [ -d "$d" ] && printf '%s\n' "$d"; done
}
grep_src() { # layer, extended-regex -> matching lines (file:line:text)
  local d; for d in $(src_dirs "$1"); do grep -rnE "$2" "$d" --include='*.kt' 2>/dev/null; done
}
# non-comment plugin and dependency lines of a build.gradle.kts (project accessors, catalog aliases, plugins)
deps_of() { grep -E 'projects\.|libs\.|id\("' "$(mod_dir "$1")/build.gradle.kts" 2>/dev/null | grep -vE '^[[:space:]]*//' || true; }
# build files outside .opencode/build output whose dependency lines match a regex
build_files_matching() { grep -rlE --include=build.gradle.kts --exclude-dir=build --exclude-dir=.gradle --exclude-dir=.opencode --exclude-dir=build-logic "$1" . 2>/dev/null || true; }

printf 'Verifying feature "%s" in %s\n\n' "$F" "$ROOT"

# ---------------------------------------------------------------- M: modules
for l in domain api impl; do
  if has_mod "$l"; then emit ok M1 "module $(mod_dir "$l") exists with build.gradle.kts"
  else emit fail M1 "missing $(mod_dir "$l")/build.gradle.kts"; fi
done
if has_mod data; then emit ok M1 "module $(mod_dir data) exists with build.gradle.kts"
else emit na M1 "no $(mod_dir data) (data module is optional: only needed for persistence or network)"; fi

if ! has_mod domain && ! has_mod api && ! has_mod impl; then
  printf '\nNo modules found for feature "%s". Create the modules first.\n' "$F"
  printf '\nSummary: %d passed, %d FAILED, %d warning, %d not applicable, %d not run\n' "$PASSED" "$FAILED" "$WARNED" "$NA" "$NOTRUN"
  exit 1
fi

for l in $LAYERS; do
  has_mod "$l" || continue
  if grep -Fq "include(\":feature:$F-$l\")" settings.gradle.kts; then emit ok M2 "$(mod_dir "$l") is included in settings.gradle.kts"
  else emit fail M2 "$(mod_dir "$l") is not included in settings.gradle.kts (add include(\":feature:$F-$l\"))"; fi
done

# Gradle names a project after its directory; two projects with the same name collide as artifacts.
dups="$(grep -oE 'include\("[^"]+"\)' settings.gradle.kts | sed -E 's/.*:([^:"]+)"\)$/\1/' | sort | uniq -d)"
if [ -z "$dups" ]; then emit ok M3 "module names in settings.gradle.kts are unique"
else emit fail M3 "duplicate module names (directory names must be unique): $(echo $dups)"; fi

# ---------------------------------------------------------------- R: module READMEs (every included module)
acc_path() { printf '%s' "$1" | sed -E 's/^projects//; s/\./:/g; s/([A-Z])/-\1/g' | tr '[:upper:]' '[:lower:]'; }  # projects.shared.coreDomain -> :shared:core-domain
r1=""; r2=""
for p in $(sed -nE 's/^include\("(:[^"]+)"\).*/\1/p' settings.gradle.kts); do
  d="${p#:}"; d="${d//://}"; r="$d/README.md"
  if ! grep -q '^## Contents' "$r" 2>/dev/null || ! grep -q '^## Uses' "$r"; then r1="$r1 $r"; continue; fi
  for a in $(grep -vE '^[[:space:]]*//' "$d/build.gradle.kts" 2>/dev/null | grep -oE 'projects(\.[A-Za-z0-9]+)+' | sort -u); do
    grep -Fq "\`$(acc_path "$a")\`" "$r" || r2="$r2 $r($(acc_path "$a"))"
  done
done
if [ -z "$r1" ]; then emit ok R1 "every module has a README.md with ## Contents and ## Uses"
else emit fail R1 "missing README.md or its ## Contents / ## Uses section (see .opencode/guidance/templates/module-readme-template.md):$r1"; fi
if [ -n "$r2" ]; then emit fail R2 "README does not name a project dependency (list it under ## Uses):$r2"
elif [ -n "$r1" ]; then emit nr R2 "README dependency check skipped for modules failing R1"
else emit ok R2 "every README names its module's project dependencies"; fi

# ---------------------------------------------------------------- D: layer rules
if has_mod domain; then
  v="$(deps_of domain | grep -Ei 'compose|androidx\.room|ktor|koin|projects\.feature\.[A-Za-z0-9]*(Data|Impl|Api)([^A-Za-z0-9]|$)|projects\.shared\.(coreData|designsystem|navigation|corePresentation|umbrella)' || true)"
  imp="$(grep_src domain '^import (android\.|androidx\.|io\.ktor|org\.koin|org\.jetbrains\.compose)' | head -3)"
  if [ -z "$v" ] && [ -z "$imp" ]; then emit ok D1 "domain is pure Kotlin (no UI, persistence, network or DI dependencies)"
  else emit fail D1 "domain is not pure Kotlin: $(printf '%s %s' "$(echo $v)" "$(echo $imp | cut -c1-160)")"; fi
fi

if has_mod api; then
  v="$(deps_of api | grep -Ei 'projects\.feature\.|compose|koin|room' || true)"
  koin="$(grep_src api 'org\.koin' | head -2)"
  if [ -z "$v" ] && [ -z "$koin" ]; then emit ok D2 "api has no feature, UI or Koin dependencies"
  else emit fail D2 "api must stay a minimal contract: $(echo $v $koin | cut -c1-160)"; fi
  if grep_src api 'NavKey' | grep -q .; then emit ok D3 "api declares a NavKey route type"
  else emit fail D3 "no NavKey route type found in $(mod_dir api)/src/commonMain"; fi
fi

if has_mod data; then
  v="$(deps_of data | grep -Ei "$(acc_re impl)|corePresentation|designsystem|navigation|compose" || true)"
  if [ -z "$v" ]; then emit ok D4 "data does not depend on presentation, design system, navigation or impl"
  else emit fail D4 "data depends on presentation-layer modules: $(echo $v)"; fi
fi

if has_mod impl; then
  v=""
  deps_of impl | grep -Eq "$(acc_re data)" && v="impl depends on its own -data module (use domain interfaces)"
  deps_of impl | grep -Eq "$(acc_re api)" || v="$v; impl does not depend on its own -api"
  if [ -z "$v" ]; then emit ok D5 "impl depends on api and domain, not on data"
  else emit fail D5 "$v"; fi
fi

others="$(build_files_matching "$(acc_re impl)" | grep -v "^./feature/$F-" | grep -v '^./shared/umbrella-ui/' || true)"
if [ -z "$others" ]; then emit ok X1 "only umbrella-ui and the feature itself depend on $F-impl"
else emit fail X1 "other modules depend on $F-impl (use $F-api): $(echo $others)"; fi

other_data="$(build_files_matching "$(acc_re data)" | grep -v "^./feature/$F-" | grep -v '^./shared/umbrella-' || true)"
if [ -z "$other_data" ]; then emit ok X2 "no other feature or shell module depends on $F-data"
else emit warn X2 "cross-feature data reuse is an explicit MVP exception; document it: $(echo $other_data)"; fi

# ---------------------------------------------------------------- W: wiring
UMB_UI="shared/umbrella-ui/build.gradle.kts"; UMB_CORE="shared/umbrella-core/build.gradle.kts"
miss=""
has_mod impl && { grep -Eq "$(acc_re impl)" "$UMB_UI" 2>/dev/null || miss="$miss $(acc impl)"; }
has_mod api  && { grep -Eq "$(acc_re api)"  "$UMB_UI" 2>/dev/null || miss="$miss $(acc api)"; }
if [ -z "$miss" ]; then emit ok W1 "umbrella-ui depends on the feature's impl and api modules"
else emit fail W1 "$UMB_UI is missing:$miss"; fi

names=""
has_mod impl && names="$(grep_src impl '^val [A-Za-z0-9_]+ *= *module' | sed -E 's/.*val ([A-Za-z0-9_]+).*/\1/')"
if has_mod impl; then
  if [ -z "$names" ]; then emit fail W2 "no top-level Koin module (val xxxUiModule = module { ... }) in $(mod_dir impl)"
  else
    miss=""; for n in $names; do grep -rqw "$n" shared/umbrella-ui/src/commonMain 2>/dev/null || miss="$miss $n"; done
    if [ -z "$miss" ]; then emit ok W2 "impl Koin module(s) are installed in umbrella-ui: $(echo $names)"
    else emit fail W2 "impl Koin module(s) not referenced in shared/umbrella-ui/src/commonMain:$miss"; fi
  fi
  if grep_src impl 'navigation<' | grep -q .; then emit ok W3 "impl installs Navigation 3 entry providers (navigation<Route> { ... })"
  else emit fail W3 "no navigation<Route> entry provider found in $(mod_dir impl)"; fi
fi

if has_mod data; then
  fns="$(grep_src data '^fun [A-Za-z0-9_]+Module\(' | sed -E 's/.*fun ([A-Za-z0-9_]+)\(.*/\1/')"
  if [ -z "$fns" ]; then emit na W4 "$F-data declares no *Module() function to install"
  else
    miss=""; for n in $fns; do grep -rqw "$n" shared/umbrella-ui/src shared/umbrella-core/src 2>/dev/null || miss="$miss $n"; done
    if [ -z "$miss" ]; then emit ok W4 "data Koin module(s) are installed: $(echo $fns)"
    else emit fail W4 "data Koin module(s) not referenced in umbrella-ui/umbrella-core:$miss"; fi
  fi
fi

# ---------------------------------------------------------------- T: tests
for l in domain data impl; do
  has_mod "$l" || continue
  n="$(find "$(mod_dir "$l")/src" -path '*Test/*' -name '*Test.kt' 2>/dev/null | wc -l | tr -d ' ')"
  if [ "${n:-0}" -gt 0 ]; then emit ok T1 "$(mod_dir "$l") has $n test file(s)"
  else emit fail T1 "$(mod_dir "$l") has no *Test.kt under src/commonTest (or another test source set)"; fi
done

# ---------------------------------------------------------------- S: strings and design system
if has_mod impl; then
  lit="$(grep_src impl '\bText\([[:space:]]*(text[[:space:]]*=[[:space:]]*)?"' | head -5)"
  if [ -z "$lit" ]; then emit ok S1 "impl has no hardcoded Text(\"...\") literals"
  else emit warn S1 "hardcoded user-visible text (use shared/core-strings): $(echo "$lit" | head -2 | cut -c1-140 | tr '\n' ' ')"; fi
  raw="$(for d in $(src_dirs impl); do grep -rlE 'import (androidx|org\.jetbrains)\.compose\.material3' "$d" --include='*.kt' 2>/dev/null; done)"
  if [ -z "$raw" ]; then emit ok S2 "impl uses design-system components, no raw Material3 imports"
  else emit warn S2 "raw Material3 imports (document the exception or add a design-system wrapper): $(echo "$raw" | sed 's|.*/||' | tr '\n' ' ')"; fi
fi

ANDROID_STRINGS="shared/core-strings/src/commonMain/composeResources/values/strings.xml"
XCSTRINGS="iosApp/src/Localizable.xcstrings"
akeys="$( [ -f "$ANDROID_STRINGS" ] && grep -oE "name=\"${PREFIX}[A-Za-z0-9_]*\"" "$ANDROID_STRINGS" | sed -E 's/name="(.*)"/\1/' | sort -u )"
if [ -n "$akeys" ]; then emit ok S3 "$(echo "$akeys" | wc -l | tr -d ' ') Android string key(s) with prefix ${PREFIX}"
else emit warn S3 "no Android string keys with prefix ${PREFIX} in $ANDROID_STRINGS (use a different prefix? then S4 cannot compare)"; fi

# ---------------------------------------------------------------- I: iOS
ios_present=false
[ "$IOS" != no ] && [ -d "iosApp/src/$IOS_DIR" ] && ios_present=true

if [ "$IOS" = no ]; then
  emit na I1 "--no-ios: iOS checks skipped"
elif ! $ios_present; then
  emit na I1 "no iosApp/src/$IOS_DIR (pass --ios-dir <Dir> if the folder is named differently, or --no-ios)"
else
  miss=""; for sub in Views ViewModels; do [ -d "iosApp/src/$IOS_DIR/$sub" ] || miss="$miss $sub"; done
  if [ -z "$miss" ]; then emit ok I1 "iosApp/src/$IOS_DIR has Views and ViewModels"
  else emit fail I1 "iosApp/src/$IOS_DIR is missing:$miss"; fi

  if has_mod data; then
    if [ -d "iosApp/src/$IOS_DIR/Bridge" ] && find "iosApp/src/$IOS_DIR/Bridge" -name '*.swift' | grep -q .; then
      emit ok I2 "iOS bridge present in iosApp/src/$IOS_DIR/Bridge"
    else emit fail I2 "no Swift bridge in iosApp/src/$IOS_DIR/Bridge (the feature has a -data module)"; fi
    # Swift export: umbrella-core exports its api(...) project dependencies to Swift.
    if grep -Fq "api($(acc data))" "$UMB_CORE" 2>/dev/null; then
      emit ok I4 "umbrella-core exports $(acc data) to Swift (api dependency)"
    else emit fail I4 "$UMB_CORE must declare api($(acc data)) so Swift export exposes it to the iOS bridge"; fi
  fi

  tests="$(grep -rlE "$IOS_DIR|${F}" iosApp/test --include='*.swift' 2>/dev/null | wc -l | tr -d ' ')"
  if [ "${tests:-0}" -gt 0 ]; then emit ok I3 "$tests Swift test file(s) in iosApp/test reference the feature"
  else emit fail I3 "no Swift tests in iosApp/test reference $IOS_DIR"; fi

  if [ -f "$XCSTRINGS" ] && [ -f "$ANDROID_STRINGS" ] && command -v python3 >/dev/null 2>&1; then
    # Enforces best-practices/39: every Android key exists on iOS, iOS-only keys use an ios_ infix, and the
    # English values match once %1$s is converted to %@.
    s4="$(python3 -I - "$ANDROID_STRINGS" "$XCSTRINGS" "$PREFIX" <<'PY'
import json, re, sys
import xml.etree.ElementTree as ET

xml_path, xc_path, prefix = sys.argv[1:4]
esc = {"n": "\n", "t": "\t"}
unescape = lambda v: re.sub(r"\\(.)", lambda m: esc.get(m.group(1), m.group(1)), v)
android = {e.get("name"): unescape(e.text or "") for e in ET.parse(xml_path).getroot().findall("string")
           if e.get("name", "").startswith(prefix)}
ios = {}
for k, v in json.load(open(xc_path, encoding="utf-8")).get("strings", {}).items():
    if k.startswith(prefix):
        unit = v.get("localizations", {}).get("en", {}).get("stringUnit")
        ios[k] = unit["value"] if unit else None
convert = lambda v: re.sub(r"%\d+\$s", "%@", v)
only_a = sorted(set(android) - set(ios))
only_i = sorted(set(ios) - set(android))
no_infix = [k for k in only_i if "_ios_" not in k]
mismatch = [k for k in sorted(set(android) & set(ios)) if ios[k] is not None and convert(android[k]) != ios[k]]
problems = []
if only_a: problems.append("Android keys missing on iOS: " + " ".join(only_a))
if no_infix: problems.append("iOS-only keys without an ios_ infix (rename to <prefix>ios_...): " + " ".join(no_infix))
if mismatch: problems.append("English values differ (after %1$s -> %@): " + " ".join(mismatch))
if problems:
    print("FAIL|" + " | ".join(problems))
else:
    extra = f" ({len(only_i)} iOS-only key(s) with ios_ infix)" if only_i else ""
    print(f"OK|Android and iOS strings match for prefix {prefix}: {len(android)} key(s), values in sync{extra}")
PY
)"
    case "$s4" in
      FAIL\|*) emit fail S4 "${s4#FAIL|}" ;;
      OK\|*)   emit ok S4 "${s4#OK|}" ;;
      *)       emit nr S4 "string parity check produced no result" ;;
    esac
  else
    emit nr S4 "string parity not checked (needs $ANDROID_STRINGS, $XCSTRINGS and python3)"
  fi
fi

# ---------------------------------------------------------------- E: Maestro
MA="maestro/features/$F"
if [ -f "$MA/android.yaml" ]; then
  appid="$(grep -E '^[[:space:]]*applicationId[[:space:]]*=' androidApp/build.gradle.kts | head -1 | sed -E 's/.*applicationId[[:space:]]*=[[:space:]]*"([^"]+)".*/\1/')"
  if [ -n "$appid" ] && grep -q "appId: $appid" "$MA/android.yaml"; then emit ok E1 "$MA/android.yaml exists with appId $appid"
  else emit fail E1 "$MA/android.yaml appId does not match androidApp applicationId '${appid:-unknown}'"; fi
else emit fail E1 "missing $MA/android.yaml"; fi
if $ios_present; then
  if [ -f "$MA/ios.yaml" ]; then emit ok E2 "$MA/ios.yaml exists"
  else emit fail E2 "missing $MA/ios.yaml (the feature has an iOS screen)"; fi
fi

# ---------------------------------------------------------------- B: toolchain, build, tests
LOGDIR="$ROOT/build/verify-feature"
step() { # id description command...
  local id="$1" desc="$2"; shift 2
  mkdir -p "$LOGDIR"; local log="$LOGDIR/$id.log"
  if "$@" > "$log" 2>&1; then emit ok "$id" "$desc"
  else emit fail "$id" "$desc (see $log)"; return 1; fi
}

if $QUICK; then
  emit nr B1 "--quick: Gradle build, tests, app builds and Swift tests were not run"
else
  step B1 "./gradlew assemble" ./gradlew assemble
  step B2 "./gradlew testAndroidHostTest" ./gradlew testAndroidHostTest
  step B3 "./gradlew iosSimulatorArm64Test" ./gradlew iosSimulatorArm64Test
  step B4 "./gradlew :androidApp:assembleDebug" ./gradlew :androidApp:assembleDebug
  if $ios_present; then
    if [ -z "$SIM" ]; then
      SIM="$(xcrun simctl list devices available 2>/dev/null | grep -E '^[[:space:]]+iPhone' | head -1 | sed -E 's/^[[:space:]]+//; s/ \([0-9A-F-]{36}\).*//')"
    fi
    if [ -z "$SIM" ]; then emit nr B5 "iOS build and Swift tests: no available iPhone simulator found (pass --simulator <name>)"
    else
      # xcodebuild test builds the app first (its Build Kotlin phase runs Swift export), so B5 covers the iOS app build.
      step B5 "iOS app build and Swift tests on '$SIM' (xcodebuild test -scheme iosApp)" \
        xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination "platform=iOS Simulator,name=$SIM" \
          -derivedDataPath "$LOGDIR/derived-data" CODE_SIGNING_ALLOWED=NO
    fi
  else
    emit na B5 "iOS build and Swift tests skipped (no iOS screen for this feature)"
  fi
fi

printf '\nSummary: %d passed, %d FAILED, %d warning, %d not applicable, %d not run\n' "$PASSED" "$FAILED" "$WARNED" "$NA" "$NOTRUN"
if [ "$FAILED" -gt 0 ]; then
  echo "Result: NOT READY. Fix every FAILED line, then run again."
  exit 1
fi
if $QUICK; then echo "Result: structure OK. Run without --quick before reporting success."; exit 0; fi
if [ "$NOTRUN" -gt 0 ]; then
  echo "Result: INCOMPLETE. $NOTRUN check(s) did not run (see the 'not run' lines). Do not report success until they run."
  exit 1
fi
echo "Result: structure, build and tests OK (warnings still need a look; device launch and Maestro are separate steps)."
exit 0
