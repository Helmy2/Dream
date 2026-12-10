#!/usr/bin/env bash
# Self-test for verify-feature.sh. Copies the project to a scratch directory, writes a minimal but
# structurally complete feature into it (the starter itself has no features), breaks the result in
# specific ways, and checks that verify-feature.sh reports the expected check. Never modifies the real
# project.
#
# Usage: .opencode/scripts/test-verify-feature.sh
# Needs rsync, perl and python3. Runs verify-feature.sh with --quick, so no builds are started and the
# fixture only has to be structurally right, not compile.

set -u
SRC="$(cd "$(dirname "$0")/../.." && pwd)"
F="demo"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
W="$TMP/w"

PASS=0; FAIL=0
put() { mkdir -p "$(dirname "$W/$1")"; cat > "$W/$1"; }   # put <relative path>  (content on stdin)

# A feature "demo" that passes every structural check: four modules, wiring, tests, strings, iOS, Maestro.
fixture() {
  local K=src/commonMain/kotlin/com/dream/template/feature/demo T=src/commonTest/kotlin/com/dream/template/feature/demo
  perl -pi -e 's/^(include\(":androidApp"\))/include(":feature:demo-domain")\ninclude(":feature:demo-data")\ninclude(":feature:demo-api")\ninclude(":feature:demo-impl")\n$1/' "$W/settings.gradle.kts"
  perl -0pi -e 's/(commonMain\.dependencies \{)/$1\n            api(projects.feature.demoData)\n            api(projects.feature.demoDomain)/' "$W/shared/umbrella-core/build.gradle.kts"
  perl -0pi -e 's/(commonMain\.dependencies \{)/$1\n            api(projects.feature.demoApi)\n            implementation(projects.feature.demoImpl)/' "$W/shared/umbrella-ui/build.gradle.kts"
  put shared/umbrella-ui/src/commonMain/kotlin/com/dream/template/shared/di/DemoWiring.kt <<'EOF'
package com.dream.template.shared.di
val demoModules = listOf(demoDataModule(), demoUiModule)
EOF
  put feature/demo-domain/build.gradle.kts <<'EOF'
plugins { id("dream.kmp.library") }
kotlin { sourceSets { commonMain.dependencies { api(projects.shared.coreDomain) } } }
EOF
  put feature/demo-domain/$K/domain/DemoItem.kt <<<'package com.dream.template.feature.demo.domain
data class DemoItem(val id: String)'
  put feature/demo-domain/$T/domain/DemoItemTest.kt <<<'class DemoItemTest'
  put feature/demo-data/build.gradle.kts <<'EOF'
plugins { id("dream.kmp.library") }
kotlin { sourceSets { commonMain.dependencies { api(projects.feature.demoDomain); implementation(libs.koin.core) } } }
EOF
  put feature/demo-data/$K/data/DemoDataModule.kt <<<'package com.dream.template.feature.demo.data
fun demoDataModule() = module { }'
  put feature/demo-data/$T/data/DemoRepositoryTest.kt <<<'class DemoRepositoryTest'
  put feature/demo-api/build.gradle.kts <<'EOF'
plugins { id("dream.kmp.library") }
kotlin { sourceSets { commonMain.dependencies { api(libs.navigation3.runtime) } } }
EOF
  put feature/demo-api/$K/api/DemoRoute.kt <<<'package com.dream.template.feature.demo.api
data object DemoRoute : NavKey'
  put feature/demo-impl/build.gradle.kts <<'EOF'
plugins { id("dream.feature.impl") }
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.feature.demoApi)
            implementation(projects.feature.demoDomain)
        }
    }
}
EOF
  put feature/demo-impl/$K/impl/di/DemoUiModule.kt <<<'package com.dream.template.feature.demo.impl.di
val demoUiModule = module { navigation<DemoRoute> { } }'
  put feature/demo-impl/$T/impl/DemoViewModelTest.kt <<<'class DemoViewModelTest'
  perl -pi -e 's|</resources>|    <string name="demo_add">Add</string>\n</resources>|' "$W/shared/core-strings/src/commonMain/composeResources/values/strings.xml"
  python3 -I - "$W/iosApp/src/Localizable.xcstrings" <<'PY'
import json, sys
p = sys.argv[1]; d = json.load(open(p))
d["strings"]["demo_add"] = {"localizations": {"en": {"stringUnit": {"state": "translated", "value": "Add"}}}}
json.dump(d, open(p, "w"), indent=2)
PY
  put iosApp/src/Demo/Views/DemoView.swift <<<'struct DemoView {}'
  put iosApp/src/Demo/ViewModels/DemoViewModel.swift <<<'final class DemoViewModel {}'
  put iosApp/src/Demo/Bridge/DemoBridge.swift <<<'final class DemoBridge {}'
  put iosApp/test/DemoViewModelTests.swift <<<'final class DemoViewModelTests {}'
  local appid; appid="$(sed -nE 's/.*applicationId = "([^"]+)".*/\1/p' "$W/androidApp/build.gradle.kts")"
  put maestro/features/demo/android.yaml <<<"appId: $appid"
  put maestro/features/demo/ios.yaml <<<'appId: com.dream.template.ios'
  local l
  printf -- '- `:feature:demo-data`\n- `:feature:demo-domain`\n' >> "$W/shared/umbrella-core/README.md"
  printf -- '- `:feature:demo-api`\n- `:feature:demo-impl`\n' >> "$W/shared/umbrella-ui/README.md"
  for l in domain data api impl; do
    printf '# :feature:demo-%s\n\n## Contents\n\n- demo\n\n## Uses\n\n- `:shared:core-domain`\n- `:feature:demo-domain`\n- `:feature:demo-api`\n' "$l" > "$W/feature/demo-$l/README.md"
  done
}

fresh() {
  rm -rf "$W"; mkdir -p "$W"
  rsync -a --exclude=build/ --exclude=.gradle/ --exclude=.kotlin/ --exclude=node_modules/ --exclude=.git/ "$SRC/" "$W/"
  fixture
}
run() { (cd "$W" && bash .opencode/scripts/verify-feature.sh "$F" --quick 2>&1); }

# expect <description> <FAILED|warning|passed-only> <check id> <mutation shell run inside the scratch copy>
expect() {
  local desc="$1" level="$2" id="$3" mutation="$4" out
  fresh
  (cd "$W" && eval "$mutation") >/dev/null 2>&1
  out="$(run)"
  if [ "$level" = clean ]; then
    if ! printf '%s\n' "$out" | grep -q '^FAILED'; then PASS=$((PASS + 1)); printf 'ok    %s\n' "$desc"
    else FAIL=$((FAIL + 1)); printf 'FAIL  %s\n        unexpected: %s\n' "$desc" "$(printf '%s\n' "$out" | grep '^FAILED' | head -2)"; fi
  elif printf '%s\n' "$out" | grep -Eq "^${level}[[:space:]]+${id}[[:space:]]"; then
    PASS=$((PASS + 1)); printf 'ok    %s\n' "$desc"
  else
    FAIL=$((FAIL + 1)); printf 'FAIL  %s (expected %s %s)\n' "$desc" "$level" "$id"
  fi
}

IMPL="feature/$F-impl"; DOM="feature/$F-domain"; DATA="feature/$F-data"; API="feature/$F-api"

expect "unmodified project has no FAILED check"                clean   -    ":"
expect "module missing from settings.gradle.kts"               FAILED  M2   "perl -ni -e 'print unless m{:feature:$F-data}' settings.gradle.kts"
expect "missing build.gradle.kts"                              FAILED  M1   "rm $API/build.gradle.kts"
expect "duplicate module name"                                 FAILED  M3   "printf 'include(\":other:$F-data\")\n' >> settings.gradle.kts"
expect "domain depends on koin"                                FAILED  D1   "perl -pi -e 's/(api\(projects.shared.coreDomain\))/\$1; implementation(libs.koin.core)/' $DOM/build.gradle.kts"
expect "api has no NavKey"                                     FAILED  D3   "grep -rl NavKey $API/src | xargs perl -pi -e 's/NavKey/Any/g'"
expect "data depends on design system"                         FAILED  D4   "perl -pi -e 's/(api\(projects.feature.demoDomain\))/\$1; implementation(projects.shared.designsystem)/' $DATA/build.gradle.kts"
expect "impl depends on its own data module"                   FAILED  D5   "perl -pi -e 's/(implementation\(projects.feature.demoApi\))/\$1\n            implementation(projects.feature.demoData)/' $IMPL/build.gradle.kts"
expect "another module depends on impl"                        FAILED  X1   "perl -0pi -e 's/(commonMain\.dependencies \{)/\$1\n            implementation(projects.feature.demoImpl)/' shared/core-testing/build.gradle.kts"
expect "umbrella-ui does not depend on impl"                   FAILED  W1   "perl -ni -e 'print unless m{projects.feature.demoImpl}' shared/umbrella-ui/build.gradle.kts"
expect "impl Koin module not installed in umbrella-ui"         FAILED  W2   "grep -rl ${F}UiModule shared/umbrella-ui/src | xargs perl -pi -e 's/${F}UiModule/otherModule/g'"
expect "impl tests deleted"                                    FAILED  T1   "rm -rf $IMPL/src/commonTest"
expect "hardcoded UI text in impl"                             warning S1   "d=\$(find $IMPL/src -name '*.kt' | head -1); printf '\nfun x(){ Text(\"hello\") }\n' >> \$d"
expect "iOS string key missing"                                FAILED  S4   "python3 -I -c \"import json;p='iosApp/src/Localizable.xcstrings';d=json.load(open(p));del d['strings']['${F}_add'];json.dump(d,open(p,'w'))\""
expect "iOS-only string key without an ios_ infix"             FAILED  S4   "python3 -I -c \"import json;p='iosApp/src/Localizable.xcstrings';d=json.load(open(p));d['strings']['${F}_orphan']=d['strings']['${F}_add'];json.dump(d,open(p,'w'))\""
expect "iOS string value differs from Android"                 FAILED  S4   "python3 -I -c \"import json;p='iosApp/src/Localizable.xcstrings';d=json.load(open(p));d['strings']['${F}_add']['localizations']['en']['stringUnit']['value']='Changed';json.dump(d,open(p,'w'))\""
expect "module README missing"                                FAILED  R1   "rm $DATA/README.md"
expect "README does not list a project dependency"            FAILED  R2   "perl -ni -e 'print unless m{:shared:core-domain}' $DOM/README.md"
expect "Maestro appId mismatch"                                FAILED  E1   "perl -pi -e 's/^appId:.*/appId: com.wrong.app/' maestro/features/$F/android.yaml"
expect "Swift tests removed"                                   FAILED  I3   "rm -f iosApp/test/*.swift"
expect "data module not exported to Swift"                     FAILED  I4   "perl -ni -e 'print unless m{api\(projects.feature.demoData\)}' shared/umbrella-core/build.gradle.kts"

printf '\n%d passed, %d failed\n' "$PASS" "$FAIL"
[ "$FAIL" -eq 0 ]
