#!/usr/bin/env bash
set -euo pipefail

output="${1:?usage: generate-release-notes.sh <output-file>}"

tag="${TAG:?TAG is required}"
version="${VERSION:?VERSION is required}"
repo="${REPO:?REPO is required}"
jar_dir="${JAR_DIR:-build/libs}"
changelog="${CHANGELOG:-CHANGELOG.md}"
download_base="https://github.com/${repo}/releases/download/${tag}"

if [ ! -f "${changelog}" ]; then
    echo "::error::${changelog} not found"
    exit 1
fi

body="$(
    awk -v ver="${version}" '
        BEGIN { target = "## [" ver }
        capture && index($0, "## [") == 1 { exit }
        capture { lines[++count] = $0; next }
        index($0, target) == 1 && substr($0, length(target) + 1, 1) == "]" { capture = 1 }
        END {
            while (count > 0) {
                if (lines[count] ~ /^[[:space:]]*$/) { count--; continue }
                if (lines[count] ~ /^\[[^]]+\]:[[:space:]]*[^[:space:]]+[[:space:]]*$/) { count--; continue }
                break
            }
            start = 1
            while (start <= count && lines[start] ~ /^[[:space:]]*$/) start++
            for (i = start; i <= count; i++) print lines[i]
        }
    ' "${changelog}"
)"

if [ -z "${body}" ]; then
    echo "::error::no section for version ${version} in ${changelog}"
    exit 1
fi

shopt -s nullglob
jars=("${jar_dir}"/*.jar)
shopt -u nullglob

if [ "${#jars[@]}" -eq 0 ]; then
    echo "::error::no jar found in ${jar_dir}"
    exit 1
fi

declare -A asset_by=()
declare -A loaders_seen=()
declare -A mcs_seen=()

for jar in "${jars[@]}"; do
    name="$(basename "${jar}")"
    if [[ "${name}" =~ -([a-z]+)-[0-9][^-+]*\+mc(.+)\.jar$ ]]; then
        loader="${BASH_REMATCH[1]}"
        mc="${BASH_REMATCH[2]}"
        asset_by["${loader}|${mc}"]="${name}"
        loaders_seen["${loader}"]=1
        mcs_seen["${mc}"]=1
    fi
done

if [ "${#asset_by[@]}" -eq 0 ]; then
    echo "::error::no jar in ${jar_dir} matches the <mod>-<loader>-<version>+mc<mc>.jar naming pattern"
    exit 1
fi

loader_order=()
for preferred in fabric quilt neoforge forge; do
    if [ -n "${loaders_seen[${preferred}]:-}" ]; then
        loader_order+=("${preferred}")
    fi
done
for loader in "${!loaders_seen[@]}"; do
    known=0
    for ordered in "${loader_order[@]}"; do
        if [ "${ordered}" = "${loader}" ]; then
            known=1
        fi
    done
    if [ "${known}" -eq 0 ]; then
        loader_order+=("${loader}")
    fi
done

loader_label() {
    case "$1" in
        fabric) printf 'Fabric' ;;
        quilt) printf 'Quilt' ;;
        neoforge) printf 'NeoForge' ;;
        forge) printf 'Forge' ;;
        *) printf '%s' "$1" ;;
    esac
}

mc_label() {
    case "$1" in
        26.1) printf '26.1.x' ;;
        *) printf '%s' "$1" ;;
    esac
}

mc_order="$(printf '%s\n' "${!mcs_seen[@]}" | sort -Vr)"

{
    printf '## 更新日志\n\n'
    printf '%s\n\n' "${body}"
    printf '## 下载\n\n'
    printf '| Minecraft |'
    for loader in "${loader_order[@]}"; do
        printf ' %s |' "$(loader_label "${loader}")"
    done
    printf '\n| :---: |'
    for loader in "${loader_order[@]}"; do
        printf ' :---: |'
    done
    printf '\n'
    while IFS= read -r mc; do
        [ -n "${mc}" ] || continue
        printf '| %s |' "$(mc_label "${mc}")"
        for loader in "${loader_order[@]}"; do
            name="${asset_by["${loader}|${mc}"]:-}"
            if [ -n "${name}" ]; then
                printf ' [下载](%s/%s) |' "${download_base}" "${name}"
            else
                printf ' - |'
            fi
        done
        printf '\n'
    done <<<"${mc_order}"
} >"${output}"

echo "Release notes written to ${output} (version ${version})"
